package com.phoneuse.model

import com.phoneuse.i18n.tr

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * An OpenAI-compatible Chat Completions backend: xAI (Grok), Google AI Studio (Gemini) and any server the user
 * enters ([com.phoneuse.app.AuthMode.COMPATIBLE]); a blank API key sends no Authorization header (local servers).
 * Streams text, function tools and images; no hosted web search ([ModelOptions.webSearch] and [ModelOptions.fast]
 * are ignored). Gemini's thought signatures ride on each call's [InputItem.FunctionCall.extra]. A server on
 * opencode.ai also gets the per-conversation `x-opencode-session` its Go and Zen gateways require ([OpenCodeGateway]).
 */
class ChatCompletionsClient(
    private val endpoint: Endpoint,
    rawApiKey: String,
    private val options: ModelOptions,
    private val http: OkHttpClient,
    /** The conversation's `x-opencode-session`; null = not an OpenCode gateway, or no id to send. */
    private val session: String? = OpenCodeGateway.sessionId(endpoint.baseUrl, options.promptCacheKey),
) : ModelClient {

    /** [baseUrl] ends with a slash; `chat/completions` and `models` are relative to it. */
    data class Endpoint(val baseUrl: String, val unauthorizedMessage: String)

    // A key pasted from a web page or PDF can carry spaces, line breaks or zero-width
    // characters inside it; trim() at save time leaves those, and the header then holds
    // a key no server accepts (#45). No real key contains whitespace, so drop it all.
    private val apiKey: String = cleanKey(rawApiKey)

    /** Which response each call came from, so a turn's calls go back as one assistant message. */
    private val callTurn = ConcurrentHashMap<String, Int>()

    /** `reasoning_content` streamed with a turn's calls (Kimi, MiniMax, DeepSeek), keyed by call id. */
    private val callReasoning = ConcurrentHashMap<String, String>()
    private val turns = AtomicInteger()

    override suspend fun next(
        instructions: String,
        input: List<InputItem>,
        tools: List<ToolSpec>,
        onTextDelta: (String) -> Unit,
    ): ModelTurn {
        var effort = options.effort.takeIf { effortKey() !in noEffort }
        var usage = endpoint.baseUrl !in noStreamOptions
        while (true) {
            try {
                return send(body(instructions, input, tools, effort, usage), onTextDelta)
            } catch (e: ModelException) {
                // Some models take no reasoning_effort, and some servers no stream_options (CLOVA Studio, SambaNova,
                // vLLM/llama.cpp returning 400 or 422): drop what the refusal names for the rest of the session, try again.
                if (e.status != 400 && e.status != 422) throw e
                val dropEffort = effort != null && rejectsEffort(e.message)
                val dropUsage = usage && rejectsStreamOptions(e.message)
                if (!dropEffort && !dropUsage) {
                    val friendly = friendlyUnsupportedError(e.status, e.message)
                    if (friendly != null) throw ModelException(e.status, friendly, retryable = false)
                    throw e
                }
                if (dropEffort) {
                    noEffort += effortKey()
                    effort = null
                }
                if (dropUsage) {
                    noStreamOptions += endpoint.baseUrl
                    usage = false
                }
            }
        }
    }

    internal fun body(instructions: String, input: List<InputItem>, tools: List<ToolSpec>, effort: String?, usage: Boolean = true): String =
        buildJsonObject {
            put("model", options.model)
            put("messages", messages(instructions, input))
            if (tools.isNotEmpty()) put("tools", buildJsonArray { tools.forEach { add(it.toJson()) } })
            put("stream", true)
            if (usage) put("stream_options", buildJsonObject { put("include_usage", true) })
            effort?.let { put("reasoning_effort", it) }
        }.toString()

    private fun messages(instructions: String, input: List<InputItem>): JsonArray = buildJsonArray {
        add(buildJsonObject {
            put("role", "system")
            put("content", instructions)
        })
        val grouped = Conversation.group(input, keepReasoning = { false }) { turn, call ->
            val id = turn.calls.last().callId
            callTurn[id] != null && callTurn[id] == callTurn[call.callId]
        }
        for (message in grouped) {
            when (message) {
                is Conversation.Assistant -> add(assistant(message))
                is Conversation.User -> {
                    // Tool messages answer the calls first; images cannot go in them, so they follow as a user message.
                    for (r in message.results) {
                        add(buildJsonObject {
                            put("role", "tool")
                            put("tool_call_id", r.callId)
                            put("content", r.output)
                        })
                    }
                    if (message.parts.isNotEmpty()) add(user(message.parts))
                }
            }
        }
    }

    private fun assistant(message: Conversation.Assistant) = buildJsonObject {
        put("role", "assistant")
        val text = message.texts.joinToString("\n\n")
        if (text.isEmpty()) put("content", null as String?) else put("content", text)
        // The reasoning the server streamed with these calls; its thinking mode refuses the round trip without it.
        message.calls.firstNotNullOfOrNull { callReasoning[it.callId] }?.let { put("reasoning_content", it) }
        if (message.calls.isNotEmpty()) {
            put("tool_calls", buildJsonArray {
                for (call in message.calls) {
                    add(buildJsonObject {
                        put("id", call.callId)
                        put("type", "function")
                        put("function", buildJsonObject {
                            put("name", call.name)
                            put("arguments", call.argumentsJson)
                        })
                        // Only Gemini's own data; another provider's (a Responses namespace) means nothing here.
                        call.extra?.takeIf { "google" in it }?.let { put("extra_content", it) }
                    })
                }
            })
        }
    }

    private fun user(parts: List<Conversation.Part>) = buildJsonObject {
        put("role", "user")
        put("content", buildJsonArray {
            for (part in parts) {
                add(when (part) {
                    is Conversation.Part.Text -> textPart(part.text)
                    is Conversation.Part.Context -> textPart(Conversation.context(part.text))
                    is Conversation.Part.Image -> buildJsonObject {
                        put("type", "image_url")
                        put("image_url", buildJsonObject { put("url", "data:${part.image.mime};base64,${part.image.base64}") })
                    }
                })
            }
        })
    }

    private fun textPart(text: String) = buildJsonObject {
        put("type", "text")
        put("text", text)
    }

    private fun ToolSpec.toJson() = buildJsonObject {
        put("type", "function")
        put("function", buildJsonObject {
            put("name", name)
            put("description", description)
            put("parameters", parameters)
        })
    }

    private fun effortKey() = endpoint.baseUrl + "|" + options.model

    /**
     * Detect providers that reject reasoning_effort, including Ollama models
     * that report they do not support thinking.
     */
    private fun rejectsStreamOptions(message: String?): Boolean =
        message != null && (message.contains("stream_options", ignoreCase = true) || message.contains("include_usage", ignoreCase = true))

    private fun rejectsEffort(message: String?): Boolean =
        message != null && (
            message.contains("reasoning_effort", ignoreCase = true) ||
            message.contains("reasoning effort", ignoreCase = true) ||
            message.contains("reasoningEffort", ignoreCase = true) ||
            message.contains("does not support thinking", ignoreCase = true) ||
            message.contains("doesn't support thinking", ignoreCase = true) ||
            message.contains("unsupported thinking", ignoreCase = true)
        )

    private suspend fun send(body: String, onTextDelta: (String) -> Unit): ModelTurn {
        val request = Request.Builder()
            .url(endpoint.baseUrl + "chat/completions")
            .apply {
                if (apiKey.isNotBlank()) header("Authorization", "Bearer $apiKey")
                // Without it OpenCode's gateways refuse the request (400), whatever the key or the model.
                session?.let { header("x-opencode-session", it) }
            }
            .post(body.toRequestBody(JSON_MEDIA_TYPE))
            .build()
        try {
            return withContext(Dispatchers.IO) { cancellable(request, onTextDelta) }
        } catch (e: ModelException) {
            if (e.status == 401 || e.status == 403) throw ModelException(e.status, keyRefused(e.status, e.message), retryable = false)
            if (e.status == 404 && looksLikeModelNotFound(e.message)) {
                throw ModelException(
                    e.status,
                    tr(
                        "The requested model or endpoint was not found on this server. Check the server address (e.g. /v1) and model name, or refresh the list.",
                        "요청한 모델 또는 주소를 이 서버에서 찾지 못했어요. 서버 주소(예: /v1)와 모델 이름을 확인하거나 목록을 새로고침해 주세요.",
                    ),
                    retryable = false,
                )
            }
            throw e
        }
    }

    /**
     * The key message with the provider's own reason, so a rejected key and a missing one read differently (#45).
     * The key itself is masked out of the reason, and a request that carried no key says so.
     */
    private fun keyRefused(status: Int, reason: String?): String {
        val key = apiKey.trim()
        val said = reason?.let { if (key.length >= 4) it.replace(key, "***") else it }?.trim().orEmpty()
        val head = if (key.isEmpty()) "HTTP $status, " + tr("no API key was sent", "API 키를 보내지 않았어요") else "HTTP $status"
        return endpoint.unauthorizedMessage + " (" + head + (if (said.isNotEmpty()) ": $said" else "") + ")"
    }

    private suspend fun cancellable(request: Request, onTextDelta: (String) -> Unit): ModelTurn = coroutineScope {
        val call = http.newCall(request)
        val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
            try { awaitCancellation() } finally { call.cancel() }
        }
        try {
            stream(call, Accumulator(onTextDelta))
        } finally {
            watcher.cancel()
        }
    }

    /** Blocking; run on an IO dispatcher. Cancelling the coroutine cancels the HTTP call. */
    private suspend fun stream(call: Call, acc: Accumulator): ModelTurn {
        try {
            call.execute().use { response ->
                acc.firstByteNs = System.nanoTime()
                if (!response.isSuccessful) {
                    val text = try { response.body?.string().orEmpty() } catch (e: IOException) { "" }
                    val msg = OpenAiResponsesClient.redactSecrets(errorMessage(text), apiKey)
                    throw ModelException(
                        response.code,
                        msg,
                        retryAfterMs = OpenAiResponsesClient.retryAfterMs { response.header(it) },
                        code = errorCode(text),
                    )
                }
                val source = response.body?.source() ?: throw ModelException(null, "stream ended early", failure = ModelFailure.STREAM_ENDED)
                val parser = SseParser()
                var done = false
                while (!done) {
                    currentCoroutineContext().ensureActive()
                    val line = source.readUtf8Line()
                    val event = if (line == null) parser.feed("") else parser.feed(line)
                    if (event != null) done = acc.chunk(event.data)
                    if (line == null) break
                }
                if (!acc.finished) throw ModelException(null, "stream ended early", failure = ModelFailure.STREAM_ENDED)
                return acc.turn()
            }
        } catch (e: IOException) {
            currentCoroutineContext().ensureActive() // a cancelled call surfaces as IOException
            throw ModelException(null, "Network error: ${OpenAiResponsesClient.redactSecrets(e.message.orEmpty(), apiKey)}", failure = ModelFailure.NETWORK)
        }
    }

    /** One streamed response: text, calls accumulated by index, usage, timings. */
    private inner class Accumulator(private val onTextDelta: (String) -> Unit) {
        private val text = StringBuilder()
        private var hasText = false
        private val reasoning = StringBuilder()
        private val calls = sortedMapOf<Int, PartialCall>()
        private var usage: Usage? = null
        val startedNs = System.nanoTime()
        var firstByteNs = 0L
        private var firstOutputNs = 0L
        var finished = false
            private set

        /** Returns true on `[DONE]`. */
        fun chunk(data: String): Boolean {
            if (data.trim() == "[DONE]") {
                finished = true
                return true
            }
            val obj = runCatching { json.parseToJsonElement(data).jsonObject }.getOrNull() ?: return false
            (obj["error"] as? JsonObject)?.let { err ->
                val code = err.string("code") ?: err.string("type")
                val msg = OpenAiResponsesClient.redactSecrets(
                    err.string("message") ?: data.take(ERROR_BODY_LIMIT),
                    apiKey,
                )
                val authErr = code == "invalid_api_key" || code == "authentication_error"
                val permanent = authErr || code in NON_RETRYABLE_CODES
                throw ModelException(if (authErr) 401 else null, msg, code = code, retryable = !permanent)
            }
            (obj["usage"] as? JsonObject)?.let { u ->
                val inTok = u.int("prompt_tokens")
                val outTok = u.int("completion_tokens")
                val cached = (u["prompt_tokens_details"] as? JsonObject)?.int("cached_tokens") ?: 0
                if (inTok != null && outTok != null) usage = Usage(inTok, outTok, cached)
            }
            val choice = (obj["choices"] as? JsonArray)?.firstOrNull() as? JsonObject ?: return false
            val delta = choice["delta"] as? JsonObject ?: choice["message"] as? JsonObject
            if (delta != null) {
                delta.string("reasoning_content")?.let { reasoning.append(it) }
                delta.string("content")?.takeIf { it.isNotEmpty() }?.let {
                    output()
                    text.append(it)
                    hasText = true
                    onTextDelta(it)
                }
                (delta["tool_calls"] as? JsonArray)?.forEachIndexed { position, element ->
                    output()
                    toolCall(element as? JsonObject ?: return@forEachIndexed, position)
                }
            }
            // Some backends end with finish_reason and usage but no [DONE].
            if (choice.string("finish_reason") != null) finished = true
            return false
        }

        private fun toolCall(c: JsonObject, position: Int) {
            val id = c.string("id")?.takeIf { it.isNotEmpty() }
            // Gemini may send whole calls without an index; a new id then starts a new call.
            val index = c.int("index") ?: when {
                id != null -> calls.entries.firstOrNull { it.value.id == id }?.key ?: (calls.keys.maxOrNull()?.plus(1) ?: position)
                else -> calls.keys.maxOrNull() ?: position
            }
            val partial = calls.getOrPut(index) { PartialCall() }
            if (id != null) partial.id = id
            (c["function"] as? JsonObject)?.let { f ->
                f.string("name")?.takeIf { it.isNotEmpty() }?.let { partial.name = it }
                f.string("arguments")?.let { partial.arguments.append(it) }
            }
            (c["extra_content"] as? JsonObject)?.let { partial.extra = it }
        }

        private fun output() {
            if (firstOutputNs == 0L) firstOutputNs = System.nanoTime()
        }

        private fun ms(ns: Long): Long? = if (ns == 0L) null else (ns - startedNs) / 1_000_000

        fun turn(): ModelTurn {
            val turn = turns.incrementAndGet()
            val out = calls.values.filter { it.name != null }.map { p ->
                val id = p.id ?: "call_" + UUID.randomUUID().toString().replace("-", "").take(24)
                callTurn[id] = turn
                if (reasoning.isNotBlank()) callReasoning[id] = reasoning.toString()
                InputItem.FunctionCall(id, p.name!!, p.arguments.toString().ifBlank { "{}" }, p.extra)
            }
            return ModelTurn(
                if (hasText) text.toString() else null, out, usage,
                firstByteMs = ms(firstByteNs), firstOutputMs = ms(firstOutputNs),
            )
        }
    }

    private class PartialCall {
        var id: String? = null
        var name: String? = null
        val arguments = StringBuilder()
        var extra: JsonObject? = null
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.int(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val NON_RETRYABLE_CODES = setOf(
            "context_length_exceeded", "insufficient_quota", "usage_limit_reached",
            "usage_not_included", "model_not_found", "invalid_request_error",
        )

        private fun errorRoot(body: String): JsonObject? {
            val parsed = runCatching { json.parseToJsonElement(body) }.getOrNull()
            // Google answers with a list of errors, xAI and OpenAI with one object.
            return (parsed as? JsonArray)?.firstOrNull() as? JsonObject ?: parsed as? JsonObject
        }

        private fun errorMessage(body: String): String {
            val error = errorRoot(body)?.get("error")
            val message = (error as? JsonObject)?.get("message")?.let { (it as? JsonPrimitive)?.contentOrNull }
                ?: (error as? JsonPrimitive)?.contentOrNull
            return (message ?: body).take(ERROR_BODY_LIMIT)
        }

        private fun errorCode(body: String): String? {
            val error = errorRoot(body)?.get("error") as? JsonObject ?: return null
            val code = (error["code"] as? JsonPrimitive)?.contentOrNull
            val type = (error["type"] as? JsonPrimitive)?.contentOrNull
            return code?.takeIf { it.isNotBlank() } ?: type?.takeIf { it.isNotBlank() }
        }

        /** [raw] with every whitespace and zero-width character removed; see the constructor. */
        internal fun cleanKey(raw: String): String = raw.filterNot { it.isWhitespace() || it in "\u200B\u200C\u200D\uFEFF" }

        /** Classifies HTTP 400/422 errors for missing tool calling or vision support on compatible/local servers. */
        internal fun friendlyUnsupportedError(status: Int?, message: String?): String? {
            if (status != 400 && status != 422) return null
            val m = message?.lowercase().orEmpty()
            val noTools = ("tool" in m || "function" in m) && (
                "not support" in m || "doesn't support" in m || "does not support" in m ||
                    "unsupported" in m || "no endpoints found that support tool" in m ||
                    "enable-auto-tool-choice" in m || "cannot call tool" in m ||
                    "tools not allowed" in m || "does not accept tool" in m ||
                    ("tool calling" in m && ("disabled" in m || "unavailable" in m || "not enabled" in m || "required" in m))
                )
            if (noTools) {
                return tr(
                    "This model doesn't support tool calling, which is required to control the phone. Pick a tool-calling model.",
                    "이 모델은 폰 조작에 필요한 도구 호출(tool calling)을 지원하지 않아요. 도구 호출을 지원하는 모델을 선택해 주세요.",
                )
            }
            val noVision = ("image" in m || "vision" in m || "multimodal" in m || "image_url" in m) && (
                "not support" in m || "doesn't support" in m || "does not support" in m ||
                    "unsupported" in m || "cannot process image" in m || "not a vision model" in m
                )
            if (noVision) {
                return tr(
                    "This model doesn't support image input. Switch to a vision model or turn off screenshots.",
                    "이 모델은 이미지 입력을 지원하지 않아요. 비전 모델을 선택하거나 스크린샷 전송을 꺼 주세요.",
                )
            }
            return null
        }

        internal fun looksLikeModelNotFound(message: String?): Boolean {
            val m = message?.lowercase().orEmpty()
            return m.isEmpty() || "model" in m || "not found" in m || "does not exist" in m
        }

        private val JSON_MEDIA_TYPE = "application/json".toMediaType()
        private const val ERROR_BODY_LIMIT = 500

        /** baseUrl|model pairs that rejected reasoning_effort; it is not sent to them again this session. */
        private val noEffort: MutableSet<String> = ConcurrentHashMap.newKeySet()

        /** Base URLs that refused stream_options; their requests go without usage in the stream this session. */
        private val noStreamOptions: MutableSet<String> = ConcurrentHashMap.newKeySet()

        /** The ids a [Endpoint] lists at `GET models`, "models/" prefix removed. Blocking. */
        fun listModels(endpoint: Endpoint, rawApiKey: String, http: OkHttpClient): List<String> {
            val apiKey = cleanKey(rawApiKey)
            val request = try {
                Request.Builder()
                    .url(endpoint.baseUrl + "models")
                    .apply { if (apiKey.isNotBlank()) header("Authorization", "Bearer $apiKey") }
                    .get()
                    .build()
            } catch (e: IllegalArgumentException) {
                throw ModelException(
                    null,
                    tr(
                        "Invalid server address. Check the URL (for example https://openrouter.ai/api/v1).",
                        "서버 주소가 올바르지 않아요. URL을 확인해 주세요 (예: https://openrouter.ai/api/v1).",
                    ),
                    retryable = false,
                )
            }
            try {
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val msg = OpenAiResponsesClient.redactSecrets(errorMessage(body), apiKey)
                        if (response.code == 401 || response.code == 403) {
                            throw ModelException(response.code, endpoint.unauthorizedMessage, retryable = false)
                        }
                        throw ModelException(response.code, msg, retryable = response.code != 404, code = errorCode(body))
                    }
                    val root = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
                        ?: throw ModelException(
                            null,
                            tr(
                                "The server didn't return a valid JSON model list. Check the server address.",
                                "서버가 올바른 JSON 모델 목록을 돌려주지 않았어요. 서버 주소를 확인해 주세요.",
                            ),
                            retryable = false,
                            failure = ModelFailure.BAD_RESPONSE,
                        )
                    val data = root["data"] as? JsonArray ?: return emptyList()
                    return data.mapNotNull { (it as? JsonObject)?.get("id") as? JsonPrimitive }
                        .mapNotNull { it.contentOrNull?.removePrefix("models/")?.takeIf(String::isNotBlank) }
                        .distinct()
                }
            } catch (e: IOException) {
                throw ModelException(null, "Network error: ${OpenAiResponsesClient.redactSecrets(e.message.orEmpty(), apiKey)}", failure = ModelFailure.NETWORK)
            }
        }
    }
}

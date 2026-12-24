package com.phoneuse.model

import com.phoneuse.agent.ModelRetry
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class ChatCompletionsErrorTest {
    private lateinit var server: MockWebServer
    private val http = OkHttpClient()

    @Before fun setUp() { server = MockWebServer().also { it.start() } }
    @After fun tearDown() { server.shutdown() }

    private fun endpoint() = ChatCompletionsClient.Endpoint(server.url("/v1/").toString(), "check the key")
    private fun sse(chunk: String) = MockResponse()
        .setHeader("Content-Type", "text/event-stream")
        .setBody("data: $chunk\n\ndata: [DONE]\n\n")

    @Test fun retriesOn422WhenReasoningEffortIsUnsupported() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(422).setBody("""{"error":{"message":"Extra field reasoning_effort not permitted"}}"""))
        server.enqueue(sse("""{"choices":[{"delta":{"content":"ok"},"finish_reason":"stop"}]}"""))
        val client = ChatCompletionsClient(endpoint(), "k", ModelOptions("vllm-422-test", fast = false, effort = "low"), http)
        assertEquals("ok", client.next("sys", listOf(InputItem.UserText("hi")), emptyList()) {}.text)
        val first = Json.parseToJsonElement(server.takeRequest().body.readUtf8()).jsonObject
        val second = Json.parseToJsonElement(server.takeRequest().body.readUtf8()).jsonObject
        assertTrue(first.containsKey("reasoning_effort"))
        assertFalse(second.containsKey("reasoning_effort"))
    }

    @Test fun classifiesToolCallingAndVisionUnsupportedErrors() {
        val noTools = ChatCompletionsClient.friendlyUnsupportedError(400, "model does not support tools")
        assertNotNull(noTools)
        val noVision = ChatCompletionsClient.friendlyUnsupportedError(422, "image_url is unsupported for this model")
        assertNotNull(noVision)
        assertNotNull(ChatCompletionsClient.friendlyUnsupportedError(400, "tool calling is disabled for this model"))
        // Must not falsely flag argument syntax bugs as missing tool-calling capability.
        assertNull(ChatCompletionsClient.friendlyUnsupportedError(400, "invalid JSON in tool calling arguments"))
        assertNull(ChatCompletionsClient.friendlyUnsupportedError(400, "messages too long"))
        assertNull(ChatCompletionsClient.friendlyUnsupportedError(500, "tools server error"))
    }

    @Test fun parsesRetryAfterHeaderErrorCodeAndMasksApiKeyOnHttpError() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(429)
                .setHeader("Retry-After", "7")
                .setBody("""{"error":{"code":"insufficient_quota","message":"quota exceeded for secret-key-9999"}}"""),
        )
        val client = ChatCompletionsClient(endpoint(), "secret-key-9999", ModelOptions("m", fast = false, effort = "low"), http)
        try {
            client.next("sys", listOf(InputItem.UserText("hi")), emptyList()) {}
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(429, e.status)
            assertEquals(7000L, e.retryAfterMs)
            assertEquals("insufficient_quota", e.code)
            assertFalse(e.message!!.contains("secret-key-9999"))
            assertTrue(e.message!!.contains("***"))
            assertFalse(ModelRetry.shouldRetry(e, attempt = 0))
        }
    }

    @Test fun classifiesInlineSseContextOverflowAndAuthErrorsAsNonRetryable() = runBlocking {
        server.enqueue(sse("""{"error":{"code":"context_length_exceeded","message":"prompt too long"}}"""))
        val client = ChatCompletionsClient(endpoint(), "k", ModelOptions("m", fast = false, effort = "low"), http)
        try {
            client.next("sys", listOf(InputItem.UserText("hi")), emptyList()) {}
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertFalse(e.retryable)
            assertTrue(ModelRetry.contextOverflow(e))
        }

        server.enqueue(sse("""{"error":{"code":"invalid_api_key","message":"bad key"}}"""))
        try {
            client.next("sys", listOf(InputItem.UserText("hi")), emptyList()) {}
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(401, e.status)
            assertFalse(e.retryable)
        }
    }

    @Test fun listModelsHandlesHtml401404AndMalformedUrlGracefully() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("<html>not json</html>"))
        try {
            ChatCompletionsClient.listModels(endpoint(), "k", http)
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertFalse(e.retryable)
            assertEquals(ModelFailure.BAD_RESPONSE, e.failure)
        }

        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":{"message":"bad key"}}"""))
        try {
            ChatCompletionsClient.listModels(endpoint(), "k", http)
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(401, e.status)
            assertFalse(e.retryable)
        }

        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"error":{"message":"not found"}}"""))
        try {
            ChatCompletionsClient.listModels(endpoint(), "k", http)
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(404, e.status)
            assertFalse(e.retryable)
        }

        try {
            ChatCompletionsClient.listModels(ChatCompletionsClient.Endpoint("not-a-valid-url/", "check"), "k", http)
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertFalse(e.retryable)
        }
    }

    @Test fun turnsToolUnsupportedErrorIntoNonRetryableClearFailure() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":{"message":"No endpoints found that support tool use"}}"""))
        val tool = ToolSpec("tap", "tap", buildJsonObject { put("type", "object") })
        val client = ChatCompletionsClient(endpoint(), "k", ModelOptions("text-only-test", fast = false, effort = "low"), http)
        try {
            client.next("sys", listOf(InputItem.UserText("hi")), listOf(tool)) {}
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(400, e.status)
            assertFalse(e.retryable)
            assertTrue(e.message!!.contains("tool calling") || e.message!!.contains("도구 호출"))
        }
    }

    @Test fun turns404ModelNotFoundIntoNonRetryableMessage() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"error":{"message":"The model 'missing-x' does not exist"}}"""))
        val client = ChatCompletionsClient(endpoint(), "k", ModelOptions("missing-x", fast = false, effort = "low"), http)
        try {
            client.next("sys", listOf(InputItem.UserText("hi")), emptyList()) {}
            fail("expected ModelException")
        } catch (e: ModelException) {
            assertEquals(404, e.status)
            assertFalse(e.retryable)
        }
    }

    @Test fun redactsExplicitKeysAndTokenPatternsInErrorMessages() {
        val explicit = "my-custom-token-42"
        val out = OpenAiResponsesClient.redactSecrets(
            "failed key=$explicit bearer=Bearer eyJhbGciOiJIUzI1NiJ9 sk-proj-abcdefghijklmnopqrstuvwxyz1234 AIzaSyD-abcdefghijklmnopqrstuvwxyz123456 ghp_1234567890abcdefghij",
            explicit,
        )
        assertFalse(out.contains(explicit))
        assertFalse(out.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertFalse(out.contains("sk-proj-"))
        assertFalse(out.contains("AIzaSyD-"))
        assertFalse(out.contains("ghp_"))
        assertTrue(out.contains("Bearer ***"))
        // Short strings (<4 chars) must not corrupt normal error prose.
        assertEquals("bad key ok", OpenAiResponsesClient.redactSecrets("bad key ok", "ok"))
    }
}

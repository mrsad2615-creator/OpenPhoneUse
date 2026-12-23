package com.phoneuse.model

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
        assertNull(ChatCompletionsClient.friendlyUnsupportedError(400, "messages too long"))
        assertNull(ChatCompletionsClient.friendlyUnsupportedError(500, "tools server error"))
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
}

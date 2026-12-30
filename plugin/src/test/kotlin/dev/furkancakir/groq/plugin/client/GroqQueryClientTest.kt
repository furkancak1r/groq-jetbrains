package dev.furkancakir.groq.plugin.client

import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.net.http.HttpClient
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference

class GroqQueryClientTest {
    @Test
    fun `builds a Sanity query URL with encoded query`() {
        assertEquals(
            "https://abc123.api.sanity.io/v2021-10-21/data/query/production?query=%2A%5B_type%20%3D%3D%20%22post%22%5D",
            GroqQueryClient.buildQueryUrl("abc123", "production", "v2021-10-21", "*[_type == \"post\"]"),
        )
        assertEquals(
            "https://abc123.api.sanity.io/v2024-01-01/data/query/staging?query=%2A",
            GroqQueryClient.buildQueryUrl("abc123", "staging", "2024-01-01", "*"),
        )
        assertThrows(IllegalArgumentException::class.java) {
            GroqQueryClient.buildQueryUrl("bad id", "production", "v2021-10-21", "*")
        }
        assertThrows(IllegalArgumentException::class.java) {
            GroqQueryClient.buildQueryUrl("abc123", "bad/dataset", "v2021-10-21", "*")
        }
        assertThrows(IllegalArgumentException::class.java) {
            GroqQueryClient.buildQueryUrl("abc123", "production", "not-a-version", "*")
        }
    }

    @Test
    fun `parses successful response and pretty prints result`() {
        val body = """{"ms":12,"query":"*[_type == \"post\"]","result":[{"_id":"a","title":"Hello"}]}"""
        val result = GroqQueryClient.parseResponse(200, body, 25)
        assertTrue(result.success)
        assertEquals(200, result.statusCode)
        assertEquals(25, result.elapsedMs)
        assertEquals(12, result.serverMs)
        assertNull(result.errorMessage)
        val json = result.resultJson.orEmpty()
        assertTrue(json.contains("\"_id\": \"a\""))
        assertTrue(json.contains("\"title\": \"Hello\""))
        assertTrue(json.lines().size > 1)
    }

    @Test
    fun `parses API error description`() {
        val body = """{"error":{"description":"syntax error near \"[\"","type":"queryParseError"}}"""
        val result = GroqQueryClient.parseResponse(400, body, 8)
        assertFalse(result.success)
        assertEquals(400, result.statusCode)
        assertEquals("syntax error near \"[\"", result.errorMessage)
        assertNull(result.resultJson)
    }

    @Test
    fun `parses non json error body and null result`() {
        val failure = GroqQueryClient.parseResponse(502, "Bad gateway", 3)
        assertFalse(failure.success)
        assertEquals("Bad gateway", failure.errorMessage)

        val nullResult = GroqQueryClient.parseResponse(200, """{"ms":1,"result":null}""", 1)
        assertTrue(nullResult.success)
        assertEquals("null", nullResult.resultJson)
    }

    @Test
    fun `executes a query against a local HTTP endpoint with token and query parameter`() {
        val seenPath = AtomicReference<String>()
        val seenQuery = AtomicReference<String>()
        val seenAuth = AtomicReference<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/v2021-10-21/data/query/production") { exchange ->
            seenPath.set(exchange.requestURI.path)
            seenQuery.set(exchange.requestURI.rawQuery)
            seenAuth.set(exchange.requestHeaders.getFirst("Authorization").orEmpty())
            val response = """{"ms":5,"result":{"count":2}}""".toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}"
            val result = GroqQueryClient.execute(
                projectId = "abc123",
                dataset = "production",
                apiVersion = "v2021-10-21",
                query = "*[_type == \"post\"]",
                token = "secret-token",
                httpClient = HttpClient.newHttpClient(),
                baseUrl = baseUrl,
            )
            assertTrue(result.success, result.errorMessage)
            assertEquals("/v2021-10-21/data/query/production", seenPath.get())
            assertEquals("query=%2A%5B_type%20%3D%3D%20%22post%22%5D", seenQuery.get())
            assertEquals("Bearer secret-token", seenAuth.get())
            assertNotNull(result.resultJson)
            assertTrue(result.resultJson.orEmpty().contains("\"count\": 2"))
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `reports unreachable endpoint as a friendly failure`() {
        val result = GroqQueryClient.execute(
            projectId = "abc123",
            dataset = "production",
            apiVersion = "v2021-10-21",
            query = "*",
            baseUrl = "http://127.0.0.1:1",
            httpClient = HttpClient.newHttpClient(),
        )
        assertFalse(result.success)
        assertEquals(0, result.statusCode)
        assertTrue(result.errorMessage.orEmpty().startsWith("Could not reach Sanity API:"))
    }
}

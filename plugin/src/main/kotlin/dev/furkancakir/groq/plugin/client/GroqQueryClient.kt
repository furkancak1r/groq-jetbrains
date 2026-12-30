package dev.furkancakir.groq.plugin.client

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

data class GroqQueryResult(
    val success: Boolean,
    val statusCode: Int,
    val elapsedMs: Long,
    val serverMs: Long? = null,
    val resultJson: String? = null,
    val errorMessage: String? = null,
    val rawBody: String? = null,
)

object GroqQueryClient {
    const val DEFAULT_API_VERSION = "v2021-10-21"

    private val projectIdPattern = Regex("[A-Za-z0-9][A-Za-z0-9-]*")
    private val datasetPattern = Regex("[A-Za-z0-9_~-]+")
    private val apiVersionPattern = Regex("v\\d{4}-\\d{2}-\\d{2}")
    private val json = Json { prettyPrint = true }
    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun buildQueryUrl(projectId: String, dataset: String, apiVersion: String, query: String): String {
        val project = validateProjectId(projectId)
        return buildQueryUrlWithBase("https://$project.api.sanity.io", projectId, dataset, apiVersion, query)
    }

    internal fun buildQueryUrlWithBase(
        baseUrl: String,
        projectId: String,
        dataset: String,
        apiVersion: String,
        query: String,
    ): String {
        validateProjectId(projectId)
        val dataSet = dataset.trim()
        require(datasetPattern.matches(dataSet)) { "Invalid Sanity dataset: '$dataset'" }
        val version = normalizeApiVersion(apiVersion)
        require(apiVersionPattern.matches(version)) { "Invalid Sanity API version: '$apiVersion'" }
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8)
            .replace("+", "%20")
            .replace("*", "%2A")
        return "${baseUrl.trimEnd('/')}/$version/data/query/$dataSet?query=$encodedQuery"
    }

    private fun validateProjectId(projectId: String): String {
        val project = projectId.trim()
        require(projectIdPattern.matches(project)) { "Invalid Sanity project ID: '$projectId'" }
        return project
    }

    fun normalizeApiVersion(apiVersion: String): String {
        val trimmed = apiVersion.trim()
        if (trimmed.isEmpty()) return DEFAULT_API_VERSION
        return if (trimmed.startsWith("v")) trimmed else "v$trimmed"
    }

    fun execute(
        projectId: String,
        dataset: String,
        apiVersion: String,
        query: String,
        token: String? = null,
        httpClient: HttpClient = defaultHttpClient(),
        baseUrl: String? = null,
    ): GroqQueryResult {
        val uri = try {
            val url = if (baseUrl == null) {
                buildQueryUrl(projectId, dataset, apiVersion, query)
            } else {
                buildQueryUrlWithBase(baseUrl, projectId, dataset, apiVersion, query)
            }
            URI.create(url)
        } catch (error: IllegalArgumentException) {
            return GroqQueryResult(false, 0, 0, errorMessage = error.message ?: "Invalid Sanity configuration.")
        }

        val requestBuilder = HttpRequest.newBuilder(uri)
            .GET()
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json")
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer ${token.trim()}")
        }

        val started = System.nanoTime()
        return try {
            val response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString())
            val elapsed = (System.nanoTime() - started) / 1_000_000
            parseResponse(response.statusCode(), response.body().orEmpty(), elapsed)
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            val elapsed = (System.nanoTime() - started) / 1_000_000
            GroqQueryResult(false, 0, elapsed, errorMessage = "Query was interrupted.")
        } catch (error: Exception) {
            val elapsed = (System.nanoTime() - started) / 1_000_000
            GroqQueryResult(
                false,
                0,
                elapsed,
                errorMessage = "Could not reach Sanity API: ${error.message ?: error.javaClass.simpleName}",
            )
        }
    }

    fun parseResponse(statusCode: Int, body: String, elapsedMs: Long): GroqQueryResult {
        val root = runCatching { jsonParser.parseToJsonElement(body) as? JsonObject }.getOrNull()
        val errorObject = root?.get("error") as? JsonObject
        if (statusCode in 200..299 && errorObject == null) {
            if (root != null && root.containsKey("result")) {
                val result = root["result"] ?: JsonNull
                val serverMs = (root["ms"] as? JsonPrimitive)?.longOrNull
                return GroqQueryResult(
                    success = true,
                    statusCode = statusCode,
                    elapsedMs = elapsedMs,
                    serverMs = serverMs,
                    resultJson = prettyJson(result),
                    rawBody = body,
                )
            }
            val fallback: JsonElement = root ?: JsonPrimitive(body)
            return GroqQueryResult(
                success = true,
                statusCode = statusCode,
                elapsedMs = elapsedMs,
                resultJson = prettyJson(fallback),
                rawBody = body,
            )
        }

        val message = (errorObject?.get("description") as? JsonPrimitive)?.contentOrNull
            ?: (errorObject?.get("message") as? JsonPrimitive)?.contentOrNull
            ?: (root?.get("message") as? JsonPrimitive)?.contentOrNull
            ?: body.trim().take(500).ifBlank { "Sanity API returned HTTP $statusCode." }
        return GroqQueryResult(
            success = false,
            statusCode = statusCode,
            elapsedMs = elapsedMs,
            errorMessage = message,
            rawBody = body,
        )
    }

    fun prettyJson(element: JsonElement): String = json.encodeToString(JsonElement.serializer(), element)

    private fun defaultHttpClient(): HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()
}

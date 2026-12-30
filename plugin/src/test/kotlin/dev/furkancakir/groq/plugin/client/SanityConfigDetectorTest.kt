package dev.furkancakir.groq.plugin.client

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class SanityConfigDetectorTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `detects projectId and dataset from sanity cli config`() {
        Files.writeString(
            tempDir.resolve("sanity.cli.ts"),
            """
                import {defineCliConfig} from 'sanity/cli'

                export default defineCliConfig({
                  api: {
                    projectId: 'abc12345',
                    dataset: 'production',
                  },
                })
            """.trimIndent(),
        )
        val config = SanityConfigDetector.detect(tempDir)
        assertEquals(SanityProjectConfig("abc12345", "production", "sanity.cli.ts"), config)
    }

    @Test
    fun `detects projectId and dataset from sanity config and env fallback`() {
        Files.writeString(
            tempDir.resolve("sanity.config.ts"),
            "export default defineConfig({ projectId: \"proj-99\", dataset: \"staging\" })",
        )
        assertEquals(
            SanityProjectConfig("proj-99", "staging", "sanity.config.ts"),
            SanityConfigDetector.detect(tempDir),
        )
    }

    @Test
    fun `falls back to env file for missing values`() {
        Files.writeString(tempDir.resolve("sanity.cli.js"), "module.exports = { api: { projectId: 'cli123' } }")
        Files.writeString(tempDir.resolve(".env"), "SANITY_STUDIO_DATASET=production\n")
        assertEquals(
            SanityProjectConfig("cli123", "production", "sanity.cli.js"),
            SanityConfigDetector.detect(tempDir),
        )
    }

    @Test
    fun `returns null when no config exists`() {
        assertNull(SanityConfigDetector.detect(tempDir))
    }

    @Test
    fun `settings override detected config and default api version is applied`() {
        val detected = SanityProjectConfig("detected", "production", "sanity.cli.ts")
        assertEquals(
            ResolvedSanityConfig("manual", "dataset", "v2024-01-01", "settings"),
            SanityConfigResolver.resolve("manual", "dataset", "v2024-01-01", detected, GroqQueryClient.DEFAULT_API_VERSION),
        )
        assertEquals(
            ResolvedSanityConfig("detected", "production", GroqQueryClient.DEFAULT_API_VERSION, "sanity.cli.ts"),
            SanityConfigResolver.resolve("", "", "", detected, GroqQueryClient.DEFAULT_API_VERSION),
        )
        assertNull(SanityConfigResolver.resolve("", "", "", null, GroqQueryClient.DEFAULT_API_VERSION))
    }
}

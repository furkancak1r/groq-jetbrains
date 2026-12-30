package dev.furkancakir.groq.plugin.client

import java.nio.file.Files
import java.nio.file.Path

data class SanityProjectConfig(
    val projectId: String,
    val dataset: String,
    val source: String,
)

data class ResolvedSanityConfig(
    val projectId: String,
    val dataset: String,
    val apiVersion: String,
    val source: String,
)

object SanityConfigDetector {
    private val candidateFiles = listOf(
        "sanity.cli.ts", "sanity.cli.js", "sanity.cli.mjs", "sanity.cli.cjs",
        "sanity.config.ts", "sanity.config.js", "sanity.config.mjs", "sanity.config.cjs",
    )
    private val envFiles = listOf(".env", ".env.local")
    private val projectIdRegex = Regex("""projectId\s*:\s*['"]([A-Za-z0-9][A-Za-z0-9-]*)['"]""")
    private val datasetRegex = Regex("""dataset\s*:\s*['"]([A-Za-z0-9_~-]+)['"]""")
    private val envProjectIdRegex = Regex("""(?m)^\s*(?:export\s+)?SANITY_STUDIO_PROJECT_ID\s*=\s*['"]?([A-Za-z0-9][A-Za-z0-9-]*)['"]?\s*$""")
    private val envDatasetRegex = Regex("""(?m)^\s*(?:export\s+)?SANITY_STUDIO_DATASET\s*=\s*['"]?([A-Za-z0-9_~-]+)['"]?\s*$""")

    fun detect(root: Path): SanityProjectConfig? {
        var projectId: String? = null
        var dataset: String? = null
        var source: String? = null

        for (name in candidateFiles) {
            val file = root.resolve(name)
            if (!Files.isRegularFile(file)) continue
            val text = runCatching { Files.readString(file) }.getOrNull() ?: continue
            val foundProjectId = projectIdRegex.find(text)?.groupValues?.get(1)
            val foundDataset = datasetRegex.find(text)?.groupValues?.get(1)
            if (foundProjectId != null && foundDataset != null) {
                return SanityProjectConfig(foundProjectId, foundDataset, name)
            }
            if (projectId == null && foundProjectId != null) {
                projectId = foundProjectId
                source = name
            }
            if (dataset == null && foundDataset != null) {
                dataset = foundDataset
                if (source == null) source = name
            }
        }

        for (name in envFiles) {
            val file = root.resolve(name)
            if (!Files.isRegularFile(file)) continue
            val text = runCatching { Files.readString(file) }.getOrNull() ?: continue
            if (projectId == null) {
                projectId = envProjectIdRegex.find(text)?.groupValues?.get(1)
            }
            if (dataset == null) {
                dataset = envDatasetRegex.find(text)?.groupValues?.get(1)
            }
            if (projectId != null && dataset != null) {
                return SanityProjectConfig(projectId, dataset, source ?: name)
            }
        }

        if (projectId != null && dataset != null) {
            return SanityProjectConfig(projectId, dataset, source ?: ".env")
        }
        return null
    }
}

object SanityConfigResolver {
    fun resolve(
        settingsProjectId: String,
        settingsDataset: String,
        settingsApiVersion: String,
        detected: SanityProjectConfig?,
        defaultApiVersion: String,
    ): ResolvedSanityConfig? {
        val projectId = settingsProjectId.trim().ifBlank { detected?.projectId.orEmpty() }
        val dataset = settingsDataset.trim().ifBlank { detected?.dataset.orEmpty() }
        if (projectId.isBlank() || dataset.isBlank()) return null
        val apiVersion = settingsApiVersion.trim().ifBlank { defaultApiVersion }
        val source = when {
            settingsProjectId.isNotBlank() && settingsDataset.isNotBlank() -> "settings"
            detected != null -> detected.source
            else -> "settings"
        }
        return ResolvedSanityConfig(projectId, dataset, apiVersion, source)
    }
}

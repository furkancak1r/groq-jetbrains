package dev.furkancakir.groq.plugin

import dev.furkancakir.groq.plugin.language.GroqFileType
import dev.furkancakir.groq.plugin.language.GroqLanguage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PluginDescriptorTest {
    private val descriptor: String by lazy {
        javaClass.classLoader.getResourceAsStream("META-INF/plugin.xml")!!
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
    }

    @Test
    fun `plugin descriptor declares id vendor platform dependency and paid product`() {
        assertTrue(descriptor.contains("<id>dev.furkancakir.groq</id>"))
        assertTrue(descriptor.contains("<name>GROQ Query</name>"))
        assertTrue(descriptor.contains("<vendor url=\"https://github.com/furkancakir\">Furkan Çakır</vendor>"))
        assertFalse(descriptor.contains("github.com/furkancakir/semantic-diff"))
        assertTrue(descriptor.contains("<version>2026.1.1</version>"))
        assertTrue(descriptor.contains("<depends>com.intellij.modules.platform</depends>"))
        assertTrue(descriptor.contains("<product-descriptor"))
        assertTrue(descriptor.contains("code=\"PGROQ\""))
        assertTrue(descriptor.contains("release-date=\"20261230\""))
        assertTrue(descriptor.contains("release-version=\"20261\""))
        assertTrue(descriptor.contains("optional=\"false\""))
        assertTrue(descriptor.contains("factoryClass=\"dev.furkancakir.groq.plugin.ui.GroqToolWindowFactory\""))
        assertTrue(descriptor.contains("class=\"dev.furkancakir.groq.plugin.ui.GroqRunAction\""))
        assertTrue(descriptor.contains("implementationClass=\"dev.furkancakir.groq.plugin.language.GroqCompletionContributor\""))
        assertTrue(descriptor.contains("instance=\"dev.furkancakir.groq.plugin.ui.GroqConfigurable\""))
    }

    @Test
    fun `GROQ language and file type are registered`() {
        assertEquals("GROQ", GroqLanguage.id)
        assertEquals("groq", GroqFileType.INSTANCE.defaultExtension)
        assertEquals("GROQ", GroqFileType.INSTANCE.name)
        assertTrue(descriptor.contains("extensions=\"groq\""))
    }
}

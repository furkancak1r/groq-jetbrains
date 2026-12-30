package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.project.Project
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy

class FileEditorManagerCompatTest {
    private val project: Project = Proxy.newProxyInstance(
        Project::class.java.classLoader,
        arrayOf(Project::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "toString" -> "fake-project"
            "hashCode" -> 1
            "equals" -> false
            else -> null
        }
    } as Project

    @Test
    fun `resolves static getInstance on older platform layouts`() {
        assertSame(StaticTarget.instance, FileEditorManagerCompat.invokeGetInstance(StaticTarget::class.java, project))
    }

    @Test
    fun `falls back to Companion getInstance on 2026_3 layouts`() {
        assertSame(CompanionTarget.instance, FileEditorManagerCompat.invokeGetInstance(CompanionTarget::class.java, project))
    }

    @Test
    fun `compiled UI bytecode does not link FileEditorManager Companion field`() {
        listOf(GroqPanel::class.java, FileEditorManagerCompat::class.java).forEach { type ->
            val resource = type.name.replace('.', '/') + ".class"
            val bytes = type.classLoader.getResourceAsStream(resource)!!.use { it.readBytes() }
            val bytecode = String(bytes, Charsets.ISO_8859_1)
            assertFalse(
                bytecode.contains("FileEditorManager\$Companion"),
                "$resource must not reference FileEditorManager\$Companion",
            )
        }
    }

    class StaticTarget {
        companion object {
            val instance = Any()

            @JvmStatic
            fun getInstance(project: Project): Any = instance
        }
    }

    class CompanionTarget {
        companion object {
            val instance = Any()

            fun getInstance(project: Project): Any = instance
        }
    }
}

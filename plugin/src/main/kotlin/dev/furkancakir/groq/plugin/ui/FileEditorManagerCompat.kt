package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import java.lang.reflect.Modifier

/**
 * Resolves `FileEditorManager.getInstance(Project)` without linking against a version-specific
 * Kotlin companion field. IntelliJ IDEA 2026.3 exposes `FileEditorManager.Companion.getInstance`,
 * while older platform releases only expose the static `getInstance(Project)` method.
 */
internal object FileEditorManagerCompat {
    fun getInstance(project: Project): FileEditorManager =
        invokeGetInstance(FileEditorManager::class.java, project) as FileEditorManager

    internal fun invokeGetInstance(type: Class<*>, project: Project): Any {
        val staticMethod = type.methods.firstOrNull { method ->
            method.name == "getInstance" &&
                Modifier.isStatic(method.modifiers) &&
                method.parameterCount == 1 &&
                method.parameterTypes[0].isAssignableFrom(Project::class.java)
        }
        if (staticMethod != null) {
            return staticMethod.invoke(null, project)
                ?: error("${type.name}.getInstance(Project) returned null")
        }

        val companion = runCatching { type.getField("Companion").get(null) }.getOrNull()
            ?: error("Neither static getInstance(Project) nor Companion.getInstance(Project) exists on ${type.name}")
        val companionMethod = companion.javaClass.methods.firstOrNull { method ->
            method.name == "getInstance" &&
                !Modifier.isStatic(method.modifiers) &&
                method.parameterCount == 1 &&
                method.parameterTypes[0].isAssignableFrom(Project::class.java)
        } ?: error("Companion.getInstance(Project) not found on ${type.name}")
        return companionMethod.invoke(companion, project)
            ?: error("${type.name}.Companion.getInstance(Project) returned null")
    }
}

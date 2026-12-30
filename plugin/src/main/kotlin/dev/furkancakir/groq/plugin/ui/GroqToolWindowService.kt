package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager

object GroqToolWindowService {
    private const val TOOL_WINDOW_ID = "GROQ Query"

    fun show(project: Project) {
        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(TOOL_WINDOW_ID) ?: return
        toolWindow.show()
        ApplicationManager.getApplication().invokeLater {
            (toolWindow.contentManager.contents.firstOrNull()?.component as? GroqPanel)?.refreshConfigLabel()
        }
    }

    fun runQuery(project: Project, query: String) {
        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(TOOL_WINDOW_ID) ?: return
        toolWindow.show()
        ApplicationManager.getApplication().invokeLater {
            (toolWindow.contentManager.contents.firstOrNull()?.component as? GroqPanel)?.loadAndRun(query)
        }
    }
}

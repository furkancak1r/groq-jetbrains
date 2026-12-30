package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class GroqToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = GroqPanel(project)
        val content = ContentFactory.getInstance().createContent(panel, "GROQ Query", false)
        content.setDisposer(panel)
        toolWindow.contentManager.addContent(content)
    }
}

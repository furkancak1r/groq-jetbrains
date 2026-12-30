package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys

class GroqRunAction : AnAction() {
    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val editor = event.getData(CommonDataKeys.EDITOR)
        val query = if (editor != null) {
            val selection = editor.selectionModel.selectedText
            if (!selection.isNullOrBlank()) selection else editor.document.text
        } else {
            ""
        }
        if (query.isBlank()) {
            GroqToolWindowService.show(project)
        } else {
            GroqToolWindowService.runQuery(project, query)
        }
    }

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabled = event.project != null
    }
}

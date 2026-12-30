package dev.furkancakir.groq.plugin.ui

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPasswordField
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import dev.furkancakir.groq.plugin.client.GroqSettings
import javax.swing.JComponent
import javax.swing.JPanel

class GroqConfigurable : Configurable {
    private val projectIdField = JBTextField()
    private val datasetField = JBTextField()
    private val apiVersionField = JBTextField()
    private val tokenField = JBPasswordField()
    private var formPanel: JPanel? = null

    override fun getDisplayName(): String = "GROQ Query"

    override fun createComponent(): JComponent {
        val hint = JBLabel(
            "<html><body style='width: 430px'>Project ID and dataset are read from these settings first. If left empty, " +
                "GROQ Query looks for <b>sanity.cli.*</b> / <b>sanity.config.*</b> and <b>.env</b> in the project root.<br>" +
                "The API token is optional and only needed for private datasets. It is stored in the IDE settings.</body></html>",
        )
        val panel = FormBuilder.createFormBuilder()
            .addComponent(hint)
            .addLabeledComponent("Sanity project ID:", projectIdField)
            .addLabeledComponent("Dataset:", datasetField)
            .addLabeledComponent("API version:", apiVersionField)
            .addLabeledComponent("API token (optional):", tokenField)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        formPanel = panel
        reset()
        return panel
    }

    override fun isModified(): Boolean {
        val settings = GroqSettings.getInstance()
        return projectIdField.text.trim() != settings.state.projectId.trim() ||
            datasetField.text.trim() != settings.state.dataset.trim() ||
            apiVersionField.text.trim() != settings.state.apiVersion.trim() ||
            tokenField.text != settings.getToken().orEmpty()
    }

    override fun apply() {
        val settings = GroqSettings.getInstance()
        settings.state.projectId = projectIdField.text.trim()
        settings.state.dataset = datasetField.text.trim()
        settings.state.apiVersion = apiVersionField.text.trim().ifEmpty { GroqSettings.DEFAULT_API_VERSION }
        settings.setToken(tokenField.text)
    }

    override fun reset() {
        val settings = GroqSettings.getInstance()
        projectIdField.text = settings.state.projectId
        datasetField.text = settings.state.dataset
        apiVersionField.text = settings.state.apiVersion
        tokenField.text = settings.getToken().orEmpty()
    }

    override fun disposeUIResources() {
        formPanel = null
    }
}

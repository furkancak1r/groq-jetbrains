package dev.furkancakir.groq.plugin.ui

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.ui.EditorTextField
import com.intellij.ui.components.JBLabel
import dev.furkancakir.groq.plugin.client.GroqQueryClient
import dev.furkancakir.groq.plugin.client.GroqQueryResult
import dev.furkancakir.groq.plugin.client.GroqSettings
import dev.furkancakir.groq.plugin.client.SanityConfigDetector
import dev.furkancakir.groq.plugin.client.SanityConfigResolver
import dev.furkancakir.groq.plugin.language.GroqFileType
import dev.furkancakir.groq.plugin.license.LicenseService
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.FlowLayout
import java.nio.file.Path
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JSplitPane
import javax.swing.SwingUtilities

class GroqPanel(private val project: Project) : JPanel(BorderLayout()), Disposable {
    private val queryEditor = EditorTextField("", project, GroqFileType.INSTANCE)
    private val resultEditor = EditorTextField("", project, PlainTextFileType.INSTANCE)
    private val runButton = JButton("Run query")
    private val loadButton = JButton("Load from editor")
    private val clearButton = JButton("Clear")
    private val settingsButton = JButton("Settings")
    private val buyButton = JButton("Buy license")
    private val licenseLabel = JBLabel()
    private val configLabel = JBLabel()
    private val statusLabel = JBLabel("Write a GROQ query and click Run query.")
    private val warningLabel = JBLabel()

    @Volatile
    private var disposed = false

    init {
        border = BorderFactory.createEmptyBorder(8, 8, 8, 8)
        queryEditor.setOneLineMode(false)
        resultEditor.setOneLineMode(false)
        resultEditor.setViewer(true)

        val licensePanel = JPanel(BorderLayout())
        licensePanel.add(licenseLabel, BorderLayout.CENTER)
        val buyPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 4, 0))
        buyPanel.add(buyButton)
        licensePanel.add(buyPanel, BorderLayout.EAST)
        buyButton.addActionListener { BrowserUtil.browse(LicenseService.MARKETPLACE_URL) }

        val configPanel = JPanel(BorderLayout())
        configPanel.add(configLabel, BorderLayout.CENTER)
        val configButtons = JPanel(FlowLayout(FlowLayout.RIGHT, 4, 0))
        configButtons.add(settingsButton)
        configPanel.add(configButtons, BorderLayout.EAST)
        settingsButton.addActionListener {
            ShowSettingsUtil.getInstance().showSettingsDialog(project, GroqConfigurable::class.java)
            refreshConfigLabel()
        }

        val toolbar = JPanel(FlowLayout(FlowLayout.LEFT, 6, 2))
        toolbar.add(runButton)
        toolbar.add(loadButton)
        toolbar.add(clearButton)

        val topPanel = JPanel()
        topPanel.layout = BoxLayout(topPanel, BoxLayout.Y_AXIS)
        licensePanel.alignmentX = LEFT_ALIGNMENT
        configPanel.alignmentX = LEFT_ALIGNMENT
        toolbar.alignmentX = LEFT_ALIGNMENT
        statusLabel.alignmentX = LEFT_ALIGNMENT
        warningLabel.alignmentX = LEFT_ALIGNMENT
        warningLabel.foreground = Color(0xB0, 0x5A, 0x00)
        topPanel.add(licensePanel)
        topPanel.add(configPanel)
        topPanel.add(toolbar)
        topPanel.add(statusLabel)
        topPanel.add(warningLabel)
        add(topPanel, BorderLayout.NORTH)

        val queryPanel = JPanel(BorderLayout())
        queryPanel.border = BorderFactory.createEmptyBorder(4, 0, 4, 0)
        queryPanel.add(JBLabel("Query"), BorderLayout.NORTH)
        queryPanel.add(queryEditor, BorderLayout.CENTER)
        queryEditor.preferredSize = Dimension(520, 220)

        val resultPanel = JPanel(BorderLayout())
        resultPanel.border = BorderFactory.createEmptyBorder(4, 0, 0, 0)
        resultPanel.add(JBLabel("Result (JSON)"), BorderLayout.NORTH)
        resultPanel.add(resultEditor, BorderLayout.CENTER)
        resultEditor.preferredSize = Dimension(520, 260)

        val splitPane = JSplitPane(JSplitPane.VERTICAL_SPLIT, queryPanel, resultPanel)
        splitPane.resizeWeight = 0.45
        splitPane.setOneTouchExpandable(true)
        splitPane.border = BorderFactory.createEmptyBorder()
        add(splitPane, BorderLayout.CENTER)

        runButton.addActionListener { runCurrentQuery() }
        loadButton.addActionListener { loadFromActiveEditor() }
        clearButton.addActionListener {
            queryEditor.text = ""
            resultEditor.text = ""
            warningLabel.text = ""
            statusLabel.text = "Cleared."
        }

        updateLicenseBanner()
        refreshConfigLabel()
    }

    fun refreshConfigLabel() {
        val resolved = resolveConfig()
        configLabel.text = if (resolved != null) {
            "Sanity: ${resolved.projectId}/${resolved.dataset} (${resolved.source})"
        } else {
            "Sanity: set projectId and dataset in Settings | Tools | GROQ Query (or add sanity.cli.ts)."
        }
    }

    fun loadAndRun(query: String) {
        queryEditor.text = query
        runCurrentQuery()
    }

    fun runCurrentQuery() {
        val query = queryEditor.text.trim()
        if (query.isEmpty()) {
            statusLabel.text = "Enter a GROQ query first."
            return
        }
        val resolved = resolveConfig()
        if (resolved == null) {
            statusLabel.text = "Sanity projectId and dataset are missing."
            warningLabel.text = "Open Settings | Tools | GROQ Query and set projectId and dataset, or add sanity.cli.ts to the project."
            return
        }
        warningLabel.text = ""
        refreshConfigLabel()
        val token = GroqSettings.getInstance().getToken()
        runButton.isEnabled = false
        statusLabel.text = "Running query against ${resolved.projectId}/${resolved.dataset}..."
        ApplicationManager.getApplication().executeOnPooledThread {
            val result = GroqQueryClient.execute(
                projectId = resolved.projectId,
                dataset = resolved.dataset,
                apiVersion = resolved.apiVersion,
                query = query,
                token = token,
            )
            ApplicationManager.getApplication().invokeLater {
                if (disposed) return@invokeLater
                applyResult(result)
            }
        }
    }

    private fun applyResult(result: GroqQueryResult) {
        runButton.isEnabled = true
        if (result.success) {
            resultEditor.text = result.resultJson.orEmpty()
            val server = result.serverMs?.let { " (Sanity ${it} ms)" } ?: ""
            statusLabel.text = "Query succeeded in ${result.elapsedMs} ms$server"
            warningLabel.text = ""
        } else {
            resultEditor.text = buildErrorText(result)
            statusLabel.text = if (result.statusCode > 0) {
                "Query failed (HTTP ${result.statusCode})"
            } else {
                "Query failed"
            }
        }
    }

    private fun buildErrorText(result: GroqQueryResult): String {
        val message = result.errorMessage ?: "Unknown error"
        val raw = result.rawBody?.trim().orEmpty()
        return if (raw.isNotEmpty() && raw != message) "$message\n\nResponse:\n$raw" else message
    }

    private fun loadFromActiveEditor() {
        val editor = FileEditorManager.getInstance(project).selectedTextEditor
        if (editor == null) {
            statusLabel.text = "No active editor."
            return
        }
        val selection = editor.selectionModel.selectedText
        queryEditor.text = selection ?: editor.document.text
        statusLabel.text = if (selection != null) "Loaded selection from editor." else "Loaded editor contents."
    }

    private fun resolveConfig() = runCatching {
        val settings = GroqSettings.getInstance()
        val detected = project.basePath?.let { SanityConfigDetector.detect(Path.of(it)) }
        SanityConfigResolver.resolve(
            settingsProjectId = settings.state.projectId,
            settingsDataset = settings.state.dataset,
            settingsApiVersion = settings.state.apiVersion,
            detected = detected,
            defaultApiVersion = GroqSettings.DEFAULT_API_VERSION,
        )
    }.getOrNull()

    private fun updateLicenseBanner() {
        val info = runCatching { LicenseService.licenseInfo() }.getOrNull()
        licenseLabel.text = info?.message ?: "Trial: ${dev.furkancakir.groq.plugin.license.TrialPolicy.TRIAL_DAYS} day(s) left."
    }

    override fun dispose() {
        disposed = true
    }
}

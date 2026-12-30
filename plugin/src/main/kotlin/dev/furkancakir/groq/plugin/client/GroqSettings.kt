package dev.furkancakir.groq.plugin.client

import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

@State(name = "GroqQuerySettings", storages = [Storage("groq-query.xml")])
class GroqSettings : PersistentStateComponent<GroqSettings.State> {
    data class State(
        var projectId: String = "",
        var dataset: String = "",
        var apiVersion: String = DEFAULT_API_VERSION,
    )

    private var currentState = State()

    override fun getState(): State = currentState

    override fun loadState(state: State) {
        currentState = state
    }

    fun getToken(): String? = runCatching {
        PropertiesComponent.getInstance().getValue(TOKEN_KEY)?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun setToken(token: String?) {
        runCatching {
            PropertiesComponent.getInstance().setValue(TOKEN_KEY, token?.trim()?.takeIf { it.isNotEmpty() })
        }
    }

    companion object {
        const val DEFAULT_API_VERSION = GroqQueryClient.DEFAULT_API_VERSION
        const val TOKEN_KEY = "dev.furkancakir.groq.token"

        fun getInstance(): GroqSettings = service()
    }
}

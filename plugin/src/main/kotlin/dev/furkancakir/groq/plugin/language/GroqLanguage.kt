package dev.furkancakir.groq.plugin.language

import com.intellij.lang.Language
import com.intellij.openapi.fileTypes.LanguageFileType
import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

object GroqLanguage : Language("GROQ") {
    override fun getDisplayName(): String = "GROQ"
    override fun isCaseSensitive(): Boolean = true
}

class GroqFileType : LanguageFileType(GroqLanguage) {
    override fun getName(): String = "GROQ"
    override fun getDescription(): String = "GROQ query file"
    override fun getDefaultExtension(): String = "groq"
    override fun getIcon(): Icon = IconLoader.getIcon("/icons/groq.svg", GroqFileType::class.java)

    companion object {
        @JvmField
        val INSTANCE = GroqFileType()
    }
}

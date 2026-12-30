package dev.furkancakir.groq.plugin.language

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey

object GroqHighlightingColors {
    val COMMENT = TextAttributesKey.createTextAttributesKey("GROQ_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
    val STRING = TextAttributesKey.createTextAttributesKey("GROQ_STRING", DefaultLanguageHighlighterColors.STRING)
    val NUMBER = TextAttributesKey.createTextAttributesKey("GROQ_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
    val KEYWORD = TextAttributesKey.createTextAttributesKey("GROQ_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
    val OPERATOR_KEYWORD = TextAttributesKey.createTextAttributesKey("GROQ_OPERATOR_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
    val FUNCTION = TextAttributesKey.createTextAttributesKey("GROQ_FUNCTION", DefaultLanguageHighlighterColors.FUNCTION_CALL)
    val NAMESPACE = TextAttributesKey.createTextAttributesKey("GROQ_NAMESPACE", DefaultLanguageHighlighterColors.CLASS_NAME)
    val VARIABLE = TextAttributesKey.createTextAttributesKey("GROQ_VARIABLE", DefaultLanguageHighlighterColors.LOCAL_VARIABLE)
    val SPECIAL_VARIABLE = TextAttributesKey.createTextAttributesKey("GROQ_SPECIAL_VARIABLE", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
    val WILDCARD = TextAttributesKey.createTextAttributesKey("GROQ_WILDCARD", DefaultLanguageHighlighterColors.KEYWORD)
    val OPERATOR = TextAttributesKey.createTextAttributesKey("GROQ_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
    val PUNCTUATION = TextAttributesKey.createTextAttributesKey("GROQ_PUNCTUATION", DefaultLanguageHighlighterColors.PARENTHESES)
    val IDENTIFIER = TextAttributesKey.createTextAttributesKey("GROQ_IDENTIFIER", DefaultLanguageHighlighterColors.IDENTIFIER)
    val BAD_CHARACTER = TextAttributesKey.createTextAttributesKey("GROQ_BAD_CHARACTER", DefaultLanguageHighlighterColors.INVALID_STRING_ESCAPE)
}

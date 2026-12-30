package dev.furkancakir.groq.plugin.language

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.tree.IElementType

class GroqSyntaxHighlighter : SyntaxHighlighterBase() {
    override fun getHighlightingLexer(): Lexer = GroqLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> = when (tokenType) {
        GroqTokenTypes.COMMENT -> arrayOf(GroqHighlightingColors.COMMENT)
        GroqTokenTypes.STRING -> arrayOf(GroqHighlightingColors.STRING)
        GroqTokenTypes.NUMBER -> arrayOf(GroqHighlightingColors.NUMBER)
        GroqTokenTypes.KEYWORD -> arrayOf(GroqHighlightingColors.KEYWORD)
        GroqTokenTypes.OPERATOR_KEYWORD -> arrayOf(GroqHighlightingColors.OPERATOR_KEYWORD)
        GroqTokenTypes.FUNCTION -> arrayOf(GroqHighlightingColors.FUNCTION)
        GroqTokenTypes.NAMESPACE -> arrayOf(GroqHighlightingColors.NAMESPACE)
        GroqTokenTypes.VARIABLE -> arrayOf(GroqHighlightingColors.VARIABLE)
        GroqTokenTypes.SPECIAL_VARIABLE -> arrayOf(GroqHighlightingColors.SPECIAL_VARIABLE)
        GroqTokenTypes.WILDCARD -> arrayOf(GroqHighlightingColors.WILDCARD)
        GroqTokenTypes.OPERATOR -> arrayOf(GroqHighlightingColors.OPERATOR)
        GroqTokenTypes.LBRACE, GroqTokenTypes.RBRACE,
        GroqTokenTypes.LBRACKET, GroqTokenTypes.RBRACKET,
        GroqTokenTypes.LPAREN, GroqTokenTypes.RPAREN,
        GroqTokenTypes.COMMA, GroqTokenTypes.COLON, GroqTokenTypes.SEMICOLON, GroqTokenTypes.DOT,
        -> arrayOf(GroqHighlightingColors.PUNCTUATION)
        GroqTokenTypes.IDENTIFIER -> arrayOf(GroqHighlightingColors.IDENTIFIER)
        GroqTokenTypes.BAD_CHARACTER -> arrayOf(GroqHighlightingColors.BAD_CHARACTER)
        else -> emptyArray()
    }
}

class GroqSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter = GroqSyntaxHighlighter()
}

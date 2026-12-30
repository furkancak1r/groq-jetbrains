package dev.furkancakir.groq.plugin.language

import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet

enum class GroqTokenKind {
    WHITESPACE,
    COMMENT,
    STRING,
    NUMBER,
    KEYWORD,
    OPERATOR_KEYWORD,
    FUNCTION,
    NAMESPACE,
    VARIABLE,
    SPECIAL_VARIABLE,
    WILDCARD,
    OPERATOR,
    LBRACE,
    RBRACE,
    LBRACKET,
    RBRACKET,
    LPAREN,
    RPAREN,
    COMMA,
    COLON,
    SEMICOLON,
    DOT,
    IDENTIFIER,
    BAD_CHARACTER,
}

object GroqTokenTypes {
    private fun type(name: String): IElementType = IElementType(name, GroqLanguage)

    val WHITESPACE: IElementType = type("GROQ_WHITESPACE")
    val COMMENT: IElementType = type("GROQ_COMMENT")
    val STRING: IElementType = type("GROQ_STRING")
    val NUMBER: IElementType = type("GROQ_NUMBER")
    val KEYWORD: IElementType = type("GROQ_KEYWORD")
    val OPERATOR_KEYWORD: IElementType = type("GROQ_OPERATOR_KEYWORD")
    val FUNCTION: IElementType = type("GROQ_FUNCTION")
    val NAMESPACE: IElementType = type("GROQ_NAMESPACE")
    val VARIABLE: IElementType = type("GROQ_VARIABLE")
    val SPECIAL_VARIABLE: IElementType = type("GROQ_SPECIAL_VARIABLE")
    val WILDCARD: IElementType = type("GROQ_WILDCARD")
    val OPERATOR: IElementType = type("GROQ_OPERATOR")
    val LBRACE: IElementType = type("GROQ_LBRACE")
    val RBRACE: IElementType = type("GROQ_RBRACE")
    val LBRACKET: IElementType = type("GROQ_LBRACKET")
    val RBRACKET: IElementType = type("GROQ_RBRACKET")
    val LPAREN: IElementType = type("GROQ_LPAREN")
    val RPAREN: IElementType = type("GROQ_RPAREN")
    val COMMA: IElementType = type("GROQ_COMMA")
    val COLON: IElementType = type("GROQ_COLON")
    val SEMICOLON: IElementType = type("GROQ_SEMICOLON")
    val DOT: IElementType = type("GROQ_DOT")
    val IDENTIFIER: IElementType = type("GROQ_IDENTIFIER")
    val BAD_CHARACTER: IElementType = type("GROQ_BAD_CHARACTER")

    val WHITESPACES: TokenSet = TokenSet.create(WHITESPACE)
    val COMMENTS: TokenSet = TokenSet.create(COMMENT)

    fun typeOf(kind: GroqTokenKind): IElementType = when (kind) {
        GroqTokenKind.WHITESPACE -> WHITESPACE
        GroqTokenKind.COMMENT -> COMMENT
        GroqTokenKind.STRING -> STRING
        GroqTokenKind.NUMBER -> NUMBER
        GroqTokenKind.KEYWORD -> KEYWORD
        GroqTokenKind.OPERATOR_KEYWORD -> OPERATOR_KEYWORD
        GroqTokenKind.FUNCTION -> FUNCTION
        GroqTokenKind.NAMESPACE -> NAMESPACE
        GroqTokenKind.VARIABLE -> VARIABLE
        GroqTokenKind.SPECIAL_VARIABLE -> SPECIAL_VARIABLE
        GroqTokenKind.WILDCARD -> WILDCARD
        GroqTokenKind.OPERATOR -> OPERATOR
        GroqTokenKind.LBRACE -> LBRACE
        GroqTokenKind.RBRACE -> RBRACE
        GroqTokenKind.LBRACKET -> LBRACKET
        GroqTokenKind.RBRACKET -> RBRACKET
        GroqTokenKind.LPAREN -> LPAREN
        GroqTokenKind.RPAREN -> RPAREN
        GroqTokenKind.COMMA -> COMMA
        GroqTokenKind.COLON -> COLON
        GroqTokenKind.SEMICOLON -> SEMICOLON
        GroqTokenKind.DOT -> DOT
        GroqTokenKind.IDENTIFIER -> IDENTIFIER
        GroqTokenKind.BAD_CHARACTER -> BAD_CHARACTER
        else -> BAD_CHARACTER
    }
}

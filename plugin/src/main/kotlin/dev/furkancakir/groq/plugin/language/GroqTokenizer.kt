package dev.furkancakir.groq.plugin.language

data class GroqToken(
    val kind: GroqTokenKind,
    val start: Int,
    val end: Int,
    val text: String,
)

object GroqBuiltins {
    val KEYWORDS = listOf("true", "false", "null")
    val OPERATOR_KEYWORDS = listOf("in", "match", "asc", "desc", "fn")
    val FUNCTIONS = listOf(
        "after", "before", "boost", "coalesce", "count", "dateTime", "defined",
        "identity", "length", "lower", "now", "order", "path", "references",
        "round", "score", "select", "string", "upper",
    )
    val SYSTEM_FIELDS = listOf("_id", "_type", "_rev", "_createdAt", "_updatedAt", "_key")
    val NAMESPACED_FUNCTIONS = listOf(
        "pt::text", "geo::distance", "math::sum", "sanity::projectId", "diff::changedAny",
    )
    val NAMESPACES = listOf("global", "pt", "geo", "math", "sanity", "diff")
}

object GroqTokenizer {
    private val keywordSet = GroqBuiltins.KEYWORDS.toSet()
    private val operatorKeywordSet = GroqBuiltins.OPERATOR_KEYWORDS.toSet()
    private val multiCharacterOperators = listOf("...", "..", "::", "->", "=>", "==", "!=", "<=", ">=", "&&", "||", "**")
    private val singleCharacterOperators = setOf('+', '-', '/', '%', '!', '<', '>', '|', '=')

    fun tokenize(source: String): List<GroqToken> {
        val tokens = mutableListOf<GroqToken>()
        var index = 0
        while (index < source.length) {
            val start = index
            val c = source[index]
            when {
                c.isWhitespace() -> {
                    while (index < source.length && source[index].isWhitespace()) index++
                    tokens += GroqToken(GroqTokenKind.WHITESPACE, start, index, source.substring(start, index))
                }

                c == '/' && source.getOrNull(index + 1) == '/' -> {
                    while (index < source.length && source[index] != '\n' && source[index] != '\r') index++
                    tokens += GroqToken(GroqTokenKind.COMMENT, start, index, source.substring(start, index))
                }

                c == '"' || c == '\'' -> {
                    index = consumeString(source, index, c)
                    tokens += GroqToken(GroqTokenKind.STRING, start, index, source.substring(start, index))
                }

                c.isDigit() || (c == '-' && source.getOrNull(index + 1)?.isDigit() == true && canStartSignedNumber(tokens)) -> {
                    index = consumeNumber(source, index)
                    tokens += GroqToken(GroqTokenKind.NUMBER, start, index, source.substring(start, index))
                }

                isIdentifierStart(c) -> {
                    index++
                    while (index < source.length && isIdentifierPart(source[index])) index++
                    val word = source.substring(start, index)
                    val kind = classifyWord(source, index, word)
                    tokens += GroqToken(kind, start, index, word)
                }

                c == '$' && source.getOrNull(index + 1)?.let(::isIdentifierStart) == true -> {
                    index += 2
                    while (index < source.length && isIdentifierPart(source[index])) index++
                    tokens += GroqToken(GroqTokenKind.VARIABLE, start, index, source.substring(start, index))
                }

                c == '@' -> {
                    index++
                    tokens += GroqToken(GroqTokenKind.SPECIAL_VARIABLE, start, index, source.substring(start, index))
                }

                c == '^' -> {
                    while (index < source.length && source[index] == '^') index++
                    tokens += GroqToken(GroqTokenKind.SPECIAL_VARIABLE, start, index, source.substring(start, index))
                }

                c == '*' -> {
                    if (source.getOrNull(index + 1) == '*') {
                        index += 2
                        tokens += GroqToken(GroqTokenKind.OPERATOR, start, index, source.substring(start, index))
                    } else {
                        index++
                        val next = nextNonWhitespace(source, index)
                        val isWildcard = next == null || next in charArrayOf('[', '{', '|', ')', ']', ',', '}')
                        val kind = if (isWildcard) GroqTokenKind.WILDCARD else GroqTokenKind.OPERATOR
                        tokens += GroqToken(kind, start, index, source.substring(start, index))
                    }
                }

                else -> {
                    val multi = multiCharacterOperators.firstOrNull { source.startsWith(it, index) }
                    when {
                        multi != null -> {
                            index += multi.length
                            tokens += GroqToken(GroqTokenKind.OPERATOR, start, index, multi)
                        }

                        c in singleCharacterOperators -> {
                            index++
                            tokens += GroqToken(GroqTokenKind.OPERATOR, start, index, source.substring(start, index))
                        }

                        else -> {
                            index++
                            val kind = when (c) {
                                '{' -> GroqTokenKind.LBRACE
                                '}' -> GroqTokenKind.RBRACE
                                '[' -> GroqTokenKind.LBRACKET
                                ']' -> GroqTokenKind.RBRACKET
                                '(' -> GroqTokenKind.LPAREN
                                ')' -> GroqTokenKind.RPAREN
                                ',' -> GroqTokenKind.COMMA
                                ':' -> GroqTokenKind.COLON
                                ';' -> GroqTokenKind.SEMICOLON
                                '.' -> GroqTokenKind.DOT
                                else -> GroqTokenKind.BAD_CHARACTER
                            }
                            tokens += GroqToken(kind, start, index, source.substring(start, index))
                        }
                    }
                }
            }
        }
        return tokens
    }

    private fun consumeString(source: String, start: Int, quote: Char): Int {
        var index = start + 1
        while (index < source.length) {
            val c = source[index]
            if (c == '\\') {
                index += if (index + 1 < source.length) 2 else 1
                continue
            }
            if (c == quote) return index + 1
            index++
        }
        return index
    }

    private fun consumeNumber(source: String, start: Int): Int {
        var index = start
        if (source[index] == '-') index++
        while (index < source.length && source[index].isDigit()) index++
        if (index + 1 < source.length && source[index] == '.' && source[index + 1].isDigit()) {
            index++
            while (index < source.length && source[index].isDigit()) index++
        }
        if (index < source.length && (source[index] == 'e' || source[index] == 'E')) {
            var exponent = index + 1
            if (exponent < source.length && (source[exponent] == '+' || source[exponent] == '-')) exponent++
            if (exponent < source.length && source[exponent].isDigit()) {
                index = exponent
                while (index < source.length && source[index].isDigit()) index++
            }
        }
        return index
    }

    private fun classifyWord(source: String, end: Int, word: String): GroqTokenKind {
        val next = nextNonWhitespace(source, end)
        if (next == '(') return GroqTokenKind.FUNCTION
        if (next == ':' && source.getOrNull(end + 1) == ':' && isNamespaceWord(word)) {
            return GroqTokenKind.NAMESPACE
        }
        return when (word) {
            in keywordSet -> GroqTokenKind.KEYWORD
            in operatorKeywordSet -> GroqTokenKind.OPERATOR_KEYWORD
            else -> GroqTokenKind.IDENTIFIER
        }
    }

    private fun isNamespaceWord(word: String): Boolean =
        word in GroqBuiltins.NAMESPACES || GroqBuiltins.NAMESPACED_FUNCTIONS.any { it.startsWith("$word::") }

    private fun nextNonWhitespace(source: String, from: Int): Char? {
        var index = from
        while (index < source.length && source[index].isWhitespace()) index++
        return source.getOrNull(index)
    }

    private fun canStartSignedNumber(tokens: List<GroqToken>): Boolean {
        val previous = tokens.lastOrNull { it.kind != GroqTokenKind.WHITESPACE && it.kind != GroqTokenKind.COMMENT }
            ?: return true
        return previous.kind in setOf(
            GroqTokenKind.OPERATOR,
            GroqTokenKind.LBRACE,
            GroqTokenKind.LBRACKET,
            GroqTokenKind.LPAREN,
            GroqTokenKind.COMMA,
            GroqTokenKind.COLON,
            GroqTokenKind.SEMICOLON,
            GroqTokenKind.KEYWORD,
            GroqTokenKind.OPERATOR_KEYWORD,
        )
    }

    private fun isIdentifierStart(c: Char): Boolean = c in 'a'..'z' || c in 'A'..'Z' || c == '_'

    private fun isIdentifierPart(c: Char): Boolean = isIdentifierStart(c) || c in '0'..'9'
}

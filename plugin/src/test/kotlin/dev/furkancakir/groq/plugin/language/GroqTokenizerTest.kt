package dev.furkancakir.groq.plugin.language

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GroqTokenizerTest {
    private fun significant(source: String): List<Pair<GroqTokenKind, String>> =
        GroqTokenizer.tokenize(source)
            .filter { it.kind != GroqTokenKind.WHITESPACE && it.kind != GroqTokenKind.COMMENT }
            .map { it.kind to it.text }

    @Test
    fun `tokenizes a representative GROQ query`() {
        val query = """*[_type == "post" && defined(slug.current)] | order(publishedAt desc)[0...10] { title, "slug": slug.current, "author": author->{name} }"""
        assertEquals(
            listOf(
                GroqTokenKind.WILDCARD to "*",
                GroqTokenKind.LBRACKET to "[",
                GroqTokenKind.IDENTIFIER to "_type",
                GroqTokenKind.OPERATOR to "==",
                GroqTokenKind.STRING to "\"post\"",
                GroqTokenKind.OPERATOR to "&&",
                GroqTokenKind.FUNCTION to "defined",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.IDENTIFIER to "slug",
                GroqTokenKind.DOT to ".",
                GroqTokenKind.IDENTIFIER to "current",
                GroqTokenKind.RPAREN to ")",
                GroqTokenKind.RBRACKET to "]",
                GroqTokenKind.OPERATOR to "|",
                GroqTokenKind.FUNCTION to "order",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.IDENTIFIER to "publishedAt",
                GroqTokenKind.OPERATOR_KEYWORD to "desc",
                GroqTokenKind.RPAREN to ")",
                GroqTokenKind.LBRACKET to "[",
                GroqTokenKind.NUMBER to "0",
                GroqTokenKind.OPERATOR to "...",
                GroqTokenKind.NUMBER to "10",
                GroqTokenKind.RBRACKET to "]",
                GroqTokenKind.LBRACE to "{",
                GroqTokenKind.IDENTIFIER to "title",
                GroqTokenKind.COMMA to ",",
                GroqTokenKind.STRING to "\"slug\"",
                GroqTokenKind.COLON to ":",
                GroqTokenKind.IDENTIFIER to "slug",
                GroqTokenKind.DOT to ".",
                GroqTokenKind.IDENTIFIER to "current",
                GroqTokenKind.COMMA to ",",
                GroqTokenKind.STRING to "\"author\"",
                GroqTokenKind.COLON to ":",
                GroqTokenKind.IDENTIFIER to "author",
                GroqTokenKind.OPERATOR to "->",
                GroqTokenKind.LBRACE to "{",
                GroqTokenKind.IDENTIFIER to "name",
                GroqTokenKind.RBRACE to "}",
                GroqTokenKind.RBRACE to "}",
            ),
            significant(query),
        )
    }

    @Test
    fun `comments and escaped strings are single tokens`() {
        val source = """// a comment with "quotes" and ] bracket
            |"say \"hi\"" + 'it\'s'""".trimMargin()
        assertEquals(
            listOf(
                GroqTokenKind.STRING to "\"say \\\"hi\\\"\"",
                GroqTokenKind.OPERATOR to "+",
                GroqTokenKind.STRING to "'it\\'s'",
            ),
            significant(source),
        )
        val comment = GroqTokenizer.tokenize(source).first()
        assertEquals(GroqTokenKind.COMMENT, comment.kind)
        assertEquals("// a comment with \"quotes\" and ] bracket", comment.text)
    }

    @Test
    fun `numbers ranges and subtraction are distinguished`() {
        assertEquals(
            listOf(
                GroqTokenKind.NUMBER to "-3",
                GroqTokenKind.OPERATOR to "+",
                GroqTokenKind.NUMBER to "1.5e-2",
                GroqTokenKind.COMMA to ",",
                GroqTokenKind.NUMBER to "0",
                GroqTokenKind.OPERATOR to "..",
                GroqTokenKind.NUMBER to "10",
                GroqTokenKind.COMMA to ",",
                GroqTokenKind.NUMBER to "1",
                GroqTokenKind.OPERATOR to "...",
                GroqTokenKind.NUMBER to "5",
            ),
            significant("-3 + 1.5e-2, 0..10, 1...5"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.IDENTIFIER to "a",
                GroqTokenKind.OPERATOR to "-",
                GroqTokenKind.NUMBER to "1",
            ),
            significant("a - 1"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.LBRACKET to "[",
                GroqTokenKind.NUMBER to "-1",
                GroqTokenKind.RBRACKET to "]",
            ),
            significant("[-1]"),
        )
    }

    @Test
    fun `functions namespaced calls and keywords are classified`() {
        assertEquals(
            listOf(
                GroqTokenKind.FUNCTION to "coalesce",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.IDENTIFIER to "a",
                GroqTokenKind.COMMA to ",",
                GroqTokenKind.IDENTIFIER to "b",
                GroqTokenKind.RPAREN to ")",
            ),
            significant("coalesce(a, b)"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.NAMESPACE to "pt",
                GroqTokenKind.OPERATOR to "::",
                GroqTokenKind.FUNCTION to "text",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.IDENTIFIER to "body",
                GroqTokenKind.RPAREN to ")",
            ),
            significant("pt::text(body)"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.FUNCTION to "customFn",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.NUMBER to "1",
                GroqTokenKind.RPAREN to ")",
            ),
            significant("customFn(1)"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.KEYWORD to "true",
                GroqTokenKind.KEYWORD to "false",
                GroqTokenKind.KEYWORD to "null",
                GroqTokenKind.OPERATOR_KEYWORD to "in",
                GroqTokenKind.OPERATOR_KEYWORD to "match",
                GroqTokenKind.OPERATOR_KEYWORD to "asc",
                GroqTokenKind.OPERATOR_KEYWORD to "desc",
                GroqTokenKind.OPERATOR_KEYWORD to "fn",
            ),
            significant("true false null in match asc desc fn"),
        )
    }

    @Test
    fun `variables wildcard and special tokens are recognized`() {
        assertEquals(
            listOf(
                GroqTokenKind.VARIABLE to "\$slug",
                GroqTokenKind.SPECIAL_VARIABLE to "@",
                GroqTokenKind.SPECIAL_VARIABLE to "^",
                GroqTokenKind.DOT to ".",
                GroqTokenKind.SPECIAL_VARIABLE to "^",
                GroqTokenKind.SPECIAL_VARIABLE to "^^",
            ),
            significant("\$slug @ ^.^ ^^"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.FUNCTION to "count",
                GroqTokenKind.LPAREN to "(",
                GroqTokenKind.WILDCARD to "*",
                GroqTokenKind.RPAREN to ")",
            ),
            significant("count(*)"),
        )
        assertEquals(
            listOf(
                GroqTokenKind.IDENTIFIER to "a",
                GroqTokenKind.OPERATOR to "*",
                GroqTokenKind.IDENTIFIER to "b",
            ),
            significant("a * b"),
        )
    }

    @Test
    fun `tokens cover the whole source contiguously`() {
        val source = "// comment\n*[_type == \"post\" && count(slug.current) > 0] | order(_createdAt desc)[0...5]"
        val tokens = GroqTokenizer.tokenize(source)
        var offset = 0
        for (token in tokens) {
            assertEquals(offset, token.start)
            assertEquals(source.substring(token.start, token.end), token.text)
            assertTrue(token.end > token.start)
            offset = token.end
        }
        assertEquals(source.length, offset)
    }

    @Test
    fun `builtins include keywords functions system fields and namespaces`() {
        assertTrue("true" in GroqBuiltins.KEYWORDS)
        assertTrue("null" in GroqBuiltins.KEYWORDS)
        assertTrue("coalesce" in GroqBuiltins.FUNCTIONS)
        assertTrue("dateTime" in GroqBuiltins.FUNCTIONS)
        assertTrue("pt::text" in GroqBuiltins.NAMESPACED_FUNCTIONS)
        assertTrue("_id" in GroqBuiltins.SYSTEM_FIELDS)
        assertTrue("pt" in GroqBuiltins.NAMESPACES)
    }
}

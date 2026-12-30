package dev.furkancakir.groq.plugin.language

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

class GroqLexer : LexerBase() {
    private var tokens: List<GroqToken> = emptyList()
    private var tokenIndex = 0
    private var buffer: CharSequence = ""
    private var baseOffset = 0
    private var bufferEnd = 0
    private var currentStart = 0
    private var currentEnd = 0
    private var currentType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.baseOffset = startOffset
        this.bufferEnd = endOffset
        tokens = GroqTokenizer.tokenize(buffer.subSequence(startOffset, endOffset).toString())
        tokenIndex = 0
        updateCurrentToken()
    }

    override fun getState(): Int = 0

    override fun getTokenType(): IElementType? = currentType

    override fun getTokenStart(): Int = currentStart

    override fun getTokenEnd(): Int = currentEnd

    override fun advance() {
        if (tokenIndex < tokens.size) tokenIndex++
        updateCurrentToken()
    }

    override fun getBufferSequence(): CharSequence = buffer

    override fun getBufferEnd(): Int = bufferEnd

    private fun updateCurrentToken() {
        if (tokenIndex < tokens.size) {
            val token = tokens[tokenIndex]
            currentStart = baseOffset + token.start
            currentEnd = baseOffset + token.end
            currentType = GroqTokenTypes.typeOf(token.kind)
        } else {
            currentStart = bufferEnd
            currentEnd = bufferEnd
            currentType = null
        }
    }
}

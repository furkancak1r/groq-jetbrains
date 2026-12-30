package dev.furkancakir.groq.plugin.language

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType

class GroqBraceMatcher : PairedBraceMatcher {
    private val pairs = arrayOf(
        BracePair(GroqTokenTypes.LBRACE, GroqTokenTypes.RBRACE, true),
        BracePair(GroqTokenTypes.LBRACKET, GroqTokenTypes.RBRACKET, true),
        BracePair(GroqTokenTypes.LPAREN, GroqTokenTypes.RPAREN, false),
    )

    override fun getPairs(): Array<BracePair> = pairs

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset
}

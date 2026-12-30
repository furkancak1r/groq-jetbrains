package dev.furkancakir.groq.plugin.language

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

class GroqColorSettingsPage : ColorSettingsPage {
    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = arrayOf(
        AttributesDescriptor("Comment", GroqHighlightingColors.COMMENT),
        AttributesDescriptor("String", GroqHighlightingColors.STRING),
        AttributesDescriptor("Number", GroqHighlightingColors.NUMBER),
        AttributesDescriptor("Keyword", GroqHighlightingColors.KEYWORD),
        AttributesDescriptor("Operator keyword", GroqHighlightingColors.OPERATOR_KEYWORD),
        AttributesDescriptor("Function call", GroqHighlightingColors.FUNCTION),
        AttributesDescriptor("Namespace", GroqHighlightingColors.NAMESPACE),
        AttributesDescriptor("Variable", GroqHighlightingColors.VARIABLE),
        AttributesDescriptor("Special variable", GroqHighlightingColors.SPECIAL_VARIABLE),
        AttributesDescriptor("Wildcard", GroqHighlightingColors.WILDCARD),
        AttributesDescriptor("Operator", GroqHighlightingColors.OPERATOR),
        AttributesDescriptor("Punctuation", GroqHighlightingColors.PUNCTUATION),
        AttributesDescriptor("Identifier", GroqHighlightingColors.IDENTIFIER),
        AttributesDescriptor("Bad character", GroqHighlightingColors.BAD_CHARACTER),
    )

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getDisplayName(): String = "GROQ"

    override fun getIcon(): Icon = IconLoader.getIcon("/icons/groq.svg", GroqColorSettingsPage::class.java)

    override fun getHighlighter(): SyntaxHighlighter = GroqSyntaxHighlighter()

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey>? = null

    override fun getDemoText(): String = """
        // Fetch the latest posts with their authors.
        *[_type == "post" && defined(slug.current)] | order(publishedAt desc)[0...10] {
          title,
          "slug": slug.current,
          "author": author->{name, "avatar": image.asset->url},
          "views": count(*[_type == "view" && references(^._id)]),
          "label": coalesce(title, "Untitled"),
          "hasCover": count(cover) > 0,
          "price": round(price * 1.2),
          "parent": ^.title,
          "summary": pt::text(body)[0..200]
        }
    """.trimIndent()
}

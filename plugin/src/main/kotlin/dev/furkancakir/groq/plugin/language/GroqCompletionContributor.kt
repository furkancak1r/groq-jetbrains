package dev.furkancakir.groq.plugin.language

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionType
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext

class GroqCompletionContributor : CompletionContributor() {
    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    resultSet: CompletionResultSet,
                ) {
                    GroqBuiltins.KEYWORDS.forEach {
                        resultSet.addElement(LookupElementBuilder.create(it).withTypeText("keyword"))
                    }
                    GroqBuiltins.OPERATOR_KEYWORDS.forEach {
                        resultSet.addElement(LookupElementBuilder.create(it).withTypeText("operator"))
                    }
                    GroqBuiltins.FUNCTIONS.forEach {
                        resultSet.addElement(
                            LookupElementBuilder.create(it).withTailText("()", true).withTypeText("function"),
                        )
                    }
                    GroqBuiltins.NAMESPACED_FUNCTIONS.forEach {
                        resultSet.addElement(
                            LookupElementBuilder.create(it).withTailText("()", true).withTypeText("namespaced function"),
                        )
                    }
                    GroqBuiltins.SYSTEM_FIELDS.forEach {
                        resultSet.addElement(LookupElementBuilder.create(it).withTypeText("system field"))
                    }
                    GroqBuiltins.NAMESPACES.forEach {
                        resultSet.addElement(LookupElementBuilder.create("$it::").withTypeText("namespace"))
                    }
                }
            },
        )
    }
}

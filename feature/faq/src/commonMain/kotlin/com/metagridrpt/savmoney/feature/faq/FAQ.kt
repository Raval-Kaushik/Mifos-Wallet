package com.metagridrpt.savmoney.feature.faq

import org.jetbrains.compose.resources.StringResource

internal data class FAQ(
    val faqId: Int,
    val question: StringResource,
    val answer: StringResource,
)

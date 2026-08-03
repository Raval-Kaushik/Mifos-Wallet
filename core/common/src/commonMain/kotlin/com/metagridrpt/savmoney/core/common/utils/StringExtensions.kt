package com.metagridrpt.savmoney.core.common.utils

/**
 * Whether or not string is a valid email address.
 *
 * This just checks if the string contains the "@" symbol.
 */
fun String.isValidEmail(): Boolean = contains("@")

fun maskString(input: String, maskChar: Char = '*'): String {
    if (input.length <= 3) return input

    val visibleCount = 3
    val maskLength = input.length - visibleCount

    return buildString {
        append(maskChar.toString().repeat(maskLength))
        append(input.takeLast(visibleCount))
    }
}

fun String.capitalizeWords(): String = split(" ").joinToString(" ") { it ->
    it.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

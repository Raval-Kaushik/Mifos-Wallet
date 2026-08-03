package com.savmoney.core.common

actual object CurrencyFormatter {
    actual fun format(
        balance: Double?,
        currencyCode: String?,
        maximumFractionDigits: Int?,
    ): String {
        return "$currencyCode ${
            balance?.let {
                val formattedBalance = balance.toString()
                val fractionDigits = formattedBalance.substringAfterLast(".")
                val fractionDigitsLength = fractionDigits.length
                val fractionDigitsToDisplay = if (fractionDigitsLength > maximumFractionDigits!!) {
                    fractionDigits.substring(0, maximumFractionDigits)
                } else {
                    fractionDigits
                }
                val integerDigits = formattedBalance.substringBeforeLast(".")
                val integerDigitsWithCommas =
                    integerDigits.reversed().chunked(3).joinToString(",").reversed()
                "$integerDigitsWithCommas.$fractionDigitsToDisplay"
            } ?: "0.00"
        }"
    }
}

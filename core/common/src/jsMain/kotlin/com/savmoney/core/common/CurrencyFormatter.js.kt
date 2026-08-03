package com.savmoney.core.common

actual object CurrencyFormatter {
    actual fun format(
        balance: Double?,
        currencyCode: String?,
        maximumFractionDigits: Int?,
    ): String {
        if (balance == null || currencyCode == null) {
            return ""
        }

        val options = js("{}").unsafeCast<dynamic>()
        options.style = "currency"
        options.currency = currencyCode
        if (maximumFractionDigits != null) {
            options.maximumFractionDigits = maximumFractionDigits
        }

        return try {
            js("new Intl.NumberFormat('en-US', options).format(balance)").toString()
        } catch (e: Exception) {
            console.error("Error formatting currency: ${e.message}")
            balance.toString()
        }
    }
}

package com.metagridrpt.savmoney.core.common

import java.util.Currency
import java.util.Locale

actual object CurrencyFormatter {
    // Cache for currency data
    private data class ExtendedCurrencyData(
        val symbol: String,
        val decimalPlaces: Int? = null,
        val symbolAfter: Boolean = false,
    )

    private val currencyDataMap = mutableMapOf<String, ExtendedCurrencyData>()

    // Initialize the currency data when first needed
    private fun ensureCurrencyDataInitialized() {
        if (currencyDataMap.isEmpty()) {
            initializeCurrencyData()
        }
    }

    private fun initializeCurrencyData() {
        try {
            // Instead of parsing JSON, directly populate the currencyDataMap
            mapOf(
                "USD" to ExtendedCurrencyData("$", null, false),
                "EUR" to ExtendedCurrencyData("€", null, false),
                "JPY" to ExtendedCurrencyData("¥", 0, false),
                "GBP" to ExtendedCurrencyData("£", null, false),
                "INR" to ExtendedCurrencyData("₹", null, false),
                "SEK" to ExtendedCurrencyData("kr", null, true),
                "NOK" to ExtendedCurrencyData("kr", null, true),
                "DKK" to ExtendedCurrencyData("kr", null, true),
                "HUF" to ExtendedCurrencyData("Ft", 0, true),
                "CZK" to ExtendedCurrencyData("Kč", null, true),
                "IDR" to ExtendedCurrencyData("Rp", 0, false),
                "UGX" to ExtendedCurrencyData("USh", 0, false),
            ).forEach { (code, data) -> currencyDataMap[code] = data }

            if (currencyDataMap.isEmpty()) {
                throw Exception("Failed to load any currency data")
            }
        } catch (e: Exception) {
            // Fallback to basic handling
            populateFallbackCurrencyData()
        }
    }

    // Simplified helper to determine if symbol should be after amount
    private fun shouldPlaceSymbolAfter(code: String, symbol: String): Boolean {
        return when {
            symbol == "kr" || symbol == "Ft" || symbol == "Kč" -> true
            code in listOf("SEK", "NOK", "DKK", "CZK", "HUF") -> true
            else -> false
        }
    }

    private fun populateFallbackCurrencyData() {
        // Add essential fallbacks for commonly used currencies
        // Each entry specifies symbol, decimal places (null = use system default), and symbol position
        currencyDataMap["USD"] = ExtendedCurrencyData("$", null, false)
        currencyDataMap["EUR"] = ExtendedCurrencyData("€", null, false)
        currencyDataMap["GBP"] = ExtendedCurrencyData("£", null, false)
        currencyDataMap["JPY"] = ExtendedCurrencyData("¥", 0, false)
        currencyDataMap["UGX"] = ExtendedCurrencyData("USh", 0, false)
        currencyDataMap["CZK"] = ExtendedCurrencyData("Kč", null, true)
        // Add more essential currencies as needed
    }

    // Get appropriate decimal places for the given currency
    private fun getDecimalPlaces(currencyCode: String): Int {
        // First check if we have a custom setting for this currency
        currencyDataMap[currencyCode]?.decimalPlaces?.let { return it }

        // Otherwise use the standard currency fraction digits
        return try {
            val currency = Currency.getInstance(currencyCode)
            currency.defaultFractionDigits
        } catch (e: Exception) {
            // Default to 2 decimal places if currency isn't recognized
            2
        }
    }

    actual fun format(balance: Double?, currencyCode: String?, maximumFractionDigits: Int?): String {
        if (balance == null || currencyCode.isNullOrBlank()) return ""

        ensureCurrencyDataInitialized()

        // Get currency data, or create basic data if not in our map
        val currencyData = currencyDataMap[currencyCode] ?: run {
            // Try to get system information for this currency code
            try {
                val currency = Currency.getInstance(currencyCode)
                val symbol = currency.symbol
                ExtendedCurrencyData(
                    symbol = symbol,
                    symbolAfter = shouldPlaceSymbolAfter(currencyCode, symbol),
                    decimalPlaces = if (currencyCode in listOf(
                            "JPY",
                            "KRW",
                            "HUF",
                            "IDR",
                            "UGX",
                        )
                    ) {
                        0
                    } else {
                        null
                    },
                )
            } catch (e: Exception) {
                // If currency code is invalid, just use the code as symbol
                ExtendedCurrencyData(symbol = currencyCode)
            }
        }

        try {
            // Determine decimal places to use
            val decimalPlaces = maximumFractionDigits ?: getDecimalPlaces(currencyCode)

            // Format the number with appropriate decimal places
            val formattedNumber = String.format(Locale.US, "%,.${decimalPlaces}f", balance)

            // Return formatted amount with symbol in appropriate position
            return if (currencyData.symbolAfter) {
                "$formattedNumber ${currencyData.symbol}"
            } else {
                "${currencyData.symbol} $formattedNumber"
            }
        } catch (e: Exception) {
            // Safety fallback in case of any formatting errors
            return "${currencyData.symbol} $balance"
        }
    }
}

package com.savmoney.core.common

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

actual object CurrencyFormatter {
    actual fun format(
        balance: Double?,
        currencyCode: String?,
        maximumFractionDigits: Int?,
    ): String {
        val numberFormatter = NSNumberFormatter()
        numberFormatter.numberStyle = NSNumberFormatterCurrencyStyle
        numberFormatter.currencyCode = currencyCode ?: "$"
        numberFormatter.maximumFractionDigits = (maximumFractionDigits ?: 0).toULong()
        return numberFormatter.stringFromNumber(NSNumber(balance ?: 0.0)) ?: ""
    }
}

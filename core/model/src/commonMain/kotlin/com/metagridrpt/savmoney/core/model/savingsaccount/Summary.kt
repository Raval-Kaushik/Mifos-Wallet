package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.CurrencyFormatter
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Summary(
    val currency: Currency,
    val totalDeposits: Double = 0.0,
    val totalWithdrawals: Double = 0.0,
    val totalInterestPosted: Double = 0.0,
    val accountBalance: Double = 0.0,
    val totalOverdraftInterestDerived: Long = 0,
    val interestNotPosted: Double = 0.0,
    val availableBalance: Double = 0.0,
) : Parcelable

fun Summary.formatAmount(amount: Double): String {
    return CurrencyFormatter.format(
        balance = amount,
        currencyCode = currency.code,
        maximumFractionDigits = null,
    )
}

package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.model.account.Account

@Parcelize
data class SavingAccountDetail(
    val id: Long,
    val accountNo: String,
    val depositType: DepositType,
    val clientId: Long,
    val clientName: String,
    val savingsProductId: Long,
    val savingsProductName: String,
    val fieldOfficerId: Long,
    val status: Status,
    val timeline: Timeline,
    val currency: Currency,
    val nominalAnnualInterestRate: Double,
    val withdrawalFeeForTransfers: Boolean,
    val allowOverdraft: Boolean,
    val enforceMinRequiredBalance: Boolean,
    val lienAllowed: Boolean,
    val withHoldTax: Boolean,
    val lastActiveTransactionDate: List<Long>,
    val isDormancyTrackingActive: Boolean,
    val summary: Summary,
    val transactions: List<com.metagridrpt.savmoney.core.model.savingsaccount.Transaction>,
) : Parcelable

fun SavingAccountDetail.toAccount(): Account {
    return Account(
        name = savingsProductName,
        number = accountNo,
        balance = summary.accountBalance,
        id = id,
        productId = savingsProductId,
        currency = currency,
        status = status,
    )
}

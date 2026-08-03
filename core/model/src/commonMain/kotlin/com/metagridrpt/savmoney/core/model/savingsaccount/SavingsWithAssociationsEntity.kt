package com.metagridrpt.savmoney.core.model.savingsaccount

import kotlinx.serialization.Serializable

@Serializable
data class SavingsWithAssociationsEntity(
    val id: Long,
    val accountNo: String,
    val depositType: DepositType,
    val clientId: Long,
    val clientName: String,
    val savingsProductId: Long,
    val savingsProductName: String,
    val fieldOfficerId: Long,
    val status: Status,
    val subStatus: SubStatus,
    val timeline: Timeline,
    val currency: Currency,
    val nominalAnnualInterestRate: Double,
    val interestCompoundingPeriodType: InterestPeriod = InterestPeriod(),
    val interestPostingPeriodType: InterestPeriod = InterestPeriod(),
    val interestCalculationType: InterestPeriod = InterestPeriod(),
    val interestCalculationDaysInYearType: InterestPeriod = InterestPeriod(),
    val withdrawalFeeForTransfers: Boolean,
    val allowOverdraft: Boolean,
    val enforceMinRequiredBalance: Boolean,
    val lienAllowed: Boolean,
    val withHoldTax: Boolean,
    val lastActiveTransactionDate: List<Long> = emptyList(),
    val isDormancyTrackingActive: Boolean,
    val summary: Summary,
    val transactions: List<TransactionsEntity> = emptyList(),
)

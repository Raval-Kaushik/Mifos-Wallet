package com.metagridrpt.savmoney.core.model.savingsaccount

import kotlinx.serialization.Serializable

@Serializable
data class SavingAccountEntity(
    val id: Long,
    val accountNo: String,
    val productId: Long,
    val productName: String,
    val shortProductName: String,
    val status: Status,
    val currency: Currency,
    val accountBalance: Double = 0.0,
    val accountType: AccountType,
    val timeline: Timeline,
    val subStatus: SubStatus,
    val lastActiveTransactionDate: List<Long> = emptyList(),
    val depositType: DepositType?,
    val externalId: String?,
)

package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
data class Transaction(
    val accountId: Long,
    val amount: Double,
    val date: String,
    val currency: com.metagridrpt.savmoney.core.model.savingsaccount.Currency,
    val transactionType: com.metagridrpt.savmoney.core.model.savingsaccount.TransactionType,
    val transactionId: Long,
    val accountNo: String,
    val transferId: Long?,
    val originalTransactionId: Long,
    val paymentDetailId: Long?,
) : Parcelable {
    @Serializable
    @Parcelize
    data class Type(
        val id: Long,
        val code: String,
        val value: String,
    ) : Parcelable
}

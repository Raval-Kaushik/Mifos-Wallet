package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class PaymentDetailData(
    val id: Long,
    val paymentType: PaymentType,
    val accountNumber: String,
    val checkNumber: String,
    val routingCode: String,
    val receiptNumber: String,
    val bankNumber: String,
) : Parcelable

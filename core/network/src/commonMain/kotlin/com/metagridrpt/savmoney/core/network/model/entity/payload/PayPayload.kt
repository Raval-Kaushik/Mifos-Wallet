package com.metagridrpt.savmoney.core.network.model.entity.payload

import kotlinx.serialization.Serializable

@Serializable
data class PayPayload(
    val transactionDate: String,
    val transactionAmount: Int,
    val note: String,
    val dateFormat: String,
    val paymentTypeId: Int = 1,
    val locale: String = "en",
)

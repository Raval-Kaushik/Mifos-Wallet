package com.metagridrpt.savmoney.core.model.datatables.invoice

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InvoiceEntity(
    val id: Long,
    val invoiceId: Long,
    val consumerId: String,
    val consumerName: String,
    val amount: Double,
    @SerialName("itemsbought")
    val itemsBought: String,
    val status: Long,
    val transactionId: String,
    val title: String,
    val date: String,
    val locale: String,
    val dateFormat: String,
)

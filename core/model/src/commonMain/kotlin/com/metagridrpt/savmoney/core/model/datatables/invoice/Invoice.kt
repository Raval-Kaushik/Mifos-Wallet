package com.metagridrpt.savmoney.core.model.datatables.invoice

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Invoice(
    val id: Long,
    @SerialName("client_id")
    val clientId: Long? = null,
    val consumerId: String,
    val consumerName: String,
    val amount: Double,
    @SerialName("itemsbought")
    val itemsBought: String,
    val status: Long,
    val transactionId: String,
    val invoiceId: Long,
    val title: String,
    val date: String,
    @SerialName("created_at")
    val createdAt: List<Long>,
    @SerialName("updated_at")
    val updatedAt: List<Long>,
) : Parcelable

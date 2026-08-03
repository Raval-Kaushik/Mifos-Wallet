package com.metagridrpt.savmoney.core.network.model.entity.payload

import kotlinx.serialization.Serializable

@Serializable
data class TransferPayload(
    val fromOfficeId: Int? = null,
    val fromClientId: Long? = null,
    val fromAccountType: Int? = null,
    val fromAccountId: Int? = null,
    val toOfficeId: Int? = null,
    val toClientId: Long? = null,
    val toAccountType: Int? = null,
    val toAccountId: Int? = null,
    val transferDate: String? = null,
    val transferAmount: Double? = null,
    val transferDescription: String? = null,
    val dateFormat: String? = "dd MMMM yyyy",
    val locale: String? = "en",
) {
    constructor() : this(
        fromOfficeId = null,
        fromClientId = null,
        fromAccountType = null,
        fromAccountId = null,
        toOfficeId = null,
        toClientId = null,
        toAccountType = null,
        toAccountId = null,
        transferDate = null,
        transferAmount = null,
        transferDescription = null,
    )
}

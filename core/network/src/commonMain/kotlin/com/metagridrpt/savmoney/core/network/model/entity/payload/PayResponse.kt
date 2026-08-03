package com.metagridrpt.savmoney.core.network.model.entity.payload

import kotlinx.serialization.Serializable

@Serializable
data class PayResponse(
    val officeId: Int,
    val clientId: Int,
    val savingsId: Int,
    val resourceId: Int,
    val changes: com.metagridrpt.savmoney.core.network.model.entity.payload.Change,
)

@Serializable
data class Change(
    val paymentTypeId: Int,
)

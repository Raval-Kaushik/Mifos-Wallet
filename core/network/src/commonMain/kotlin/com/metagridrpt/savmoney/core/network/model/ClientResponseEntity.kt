package com.metagridrpt.savmoney.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ClientResponseEntity(
    val officeId: Int,
    val clientId: Int,
    val resourceId: Int,
    val savingsId: Int? = null,
)

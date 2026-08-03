package com.metagridrpt.savmoney.core.network.model.entity

import kotlinx.serialization.Serializable

@Serializable
data class TPTResponse(
    val savingsId: String? = null,
    val resourceId: String? = null,
)

package com.metagridrpt.savmoney.core.network.model.entity.payload

import kotlinx.serialization.Serializable

@Serializable
data class UpdateVpaPayload(
    val externalId: String? = null,
)

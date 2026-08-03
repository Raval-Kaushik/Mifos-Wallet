package com.metagridrpt.savmoney.core.network.model.twofactor

import kotlinx.serialization.Serializable

@Serializable
data class DeliveryMethod(
    val name: String?,
    val target: String?,
)

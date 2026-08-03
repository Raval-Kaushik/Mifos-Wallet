package com.metagridrpt.savmoney.core.network.model.entity.register

import kotlinx.serialization.Serializable

@Serializable
data class UserVerify(
    val requestId: String? = null,
    val authenticationToken: String? = null,
)

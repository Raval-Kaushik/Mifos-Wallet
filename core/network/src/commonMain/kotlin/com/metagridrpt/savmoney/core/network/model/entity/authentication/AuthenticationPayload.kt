package com.metagridrpt.savmoney.core.network.model.entity.authentication

import kotlinx.serialization.Serializable

@Serializable
data class AuthenticationPayload(
    val username: String,
    val password: String,
)

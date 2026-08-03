package com.metagridrpt.savmoney.core.network.model.entity.register

import kotlinx.serialization.Serializable

@Serializable
data class RegisterPayload(
    val username: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String? = null,
    val mobileNumber: String? = null,
    val accountNumber: String? = null,
    val password: String? = null,
    val authenticationMode: String? = null,
)

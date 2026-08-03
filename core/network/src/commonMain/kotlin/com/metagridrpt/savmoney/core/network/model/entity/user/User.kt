package com.metagridrpt.savmoney.core.network.model.entity.user

import com.metagridrpt.savmoney.core.network.model.entity.Role
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val username: String,
    val userId: Long,
    val base64EncodedAuthenticationKey: String,
    val authenticated: Boolean,
    val officeId: Int,
    val officeName: String,
    val roles: List<Role> = emptyList(),
    val permissions: List<String> = emptyList(),
    val clients: List<Long> = emptyList(),
    val shouldRenewPassword: Boolean,
    val isTwoFactorAuthenticationRequired: Boolean,
)

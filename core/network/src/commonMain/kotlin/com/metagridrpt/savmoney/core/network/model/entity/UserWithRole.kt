package com.metagridrpt.savmoney.core.network.model.entity

import kotlinx.serialization.Serializable

@Serializable
data class UserWithRole(
    val id: String? = null,
    val username: String? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val email: String? = null,
    val selectedRoles: List<com.metagridrpt.savmoney.core.network.model.entity.Role>? = ArrayList(),
)

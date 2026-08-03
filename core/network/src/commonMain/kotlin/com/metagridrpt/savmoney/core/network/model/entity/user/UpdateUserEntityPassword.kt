package com.metagridrpt.savmoney.core.network.model.entity.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserEntityPassword(
    val oldPassword: String,
    val password: String,
    val repeatPassword: String,
)

@Serializable
data class UpdateUserPasswordResponse(
    val officeId: Long,
    val resourceId: Long,
    val changes: Changes,
)

@Serializable
data class Changes(
    val passwordEncoded: String,
)

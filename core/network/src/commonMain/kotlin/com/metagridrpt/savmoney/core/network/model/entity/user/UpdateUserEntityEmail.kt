package com.metagridrpt.savmoney.core.network.model.entity.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserEntityEmail(
    val email: String?,
)

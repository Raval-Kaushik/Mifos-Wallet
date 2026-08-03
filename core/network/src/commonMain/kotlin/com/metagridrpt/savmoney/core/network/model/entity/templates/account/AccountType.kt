package com.metagridrpt.savmoney.core.network.model.entity.templates.account

import kotlinx.serialization.Serializable

@Serializable
data class AccountType(
    val id: Int? = null,
    val code: String? = null,
    val value: String? = null,
)

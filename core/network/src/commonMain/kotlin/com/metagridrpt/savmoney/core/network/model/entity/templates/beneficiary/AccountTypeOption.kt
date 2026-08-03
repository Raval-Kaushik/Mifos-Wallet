package com.metagridrpt.savmoney.core.network.model.entity.templates.beneficiary

import kotlinx.serialization.Serializable

@Serializable
data class AccountTypeOption(
    val id: Int? = null,
    val code: String? = null,
    val value: String? = null,
)

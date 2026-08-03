package com.metagridrpt.savmoney.core.network.model.entity.templates.account

import kotlinx.serialization.Serializable

@Serializable
data class AccountOptionsTemplate(
    val fromAccountOptions: List<AccountOption>? = listOf(),
    val toAccountOptions: List<AccountOption>? = listOf(),
)

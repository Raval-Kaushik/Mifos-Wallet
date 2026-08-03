package com.metagridrpt.savmoney.core.network.model.entity.templates.account

import kotlinx.serialization.Serializable

@Serializable
data class AccountOption(
    val accountId: Int? = null,
    val accountNo: String? = null,
    val accountType: com.metagridrpt.savmoney.core.network.model.entity.templates.account.AccountType? = null,
    val clientId: Long? = null,
    val clientName: String? = null,
    val officeId: Int? = null,
    val officeName: String? = null,
)

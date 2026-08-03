package com.metagridrpt.savmoney.core.network.model.entity.templates.beneficiary

import kotlinx.serialization.Serializable

@Serializable
data class BeneficiaryTemplate(
    val accountTypeOptions: List<AccountTypeOption?>? = null,
)

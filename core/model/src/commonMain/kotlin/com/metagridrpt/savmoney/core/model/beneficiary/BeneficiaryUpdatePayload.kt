package com.metagridrpt.savmoney.core.model.beneficiary

import kotlinx.serialization.Serializable

@Serializable
data class BeneficiaryUpdatePayload(
    val name: String? = null,
    val transferLimit: Int = 0,
)

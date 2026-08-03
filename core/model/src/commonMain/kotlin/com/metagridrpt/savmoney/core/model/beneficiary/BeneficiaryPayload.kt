package com.metagridrpt.savmoney.core.model.beneficiary

import kotlinx.serialization.Serializable

@Serializable
data class BeneficiaryPayload(
    val locale: String? = "en_GB",
    val name: String? = null,
    val accountNumber: String? = null,
    val accountType: Int = 0,
    val transferLimit: Int = 0,
    val officeName: String? = null,
) {
    constructor() : this(
        locale = null,
        name = null,
        accountNumber = null,
        accountType = 0,
        transferLimit = 0,
        officeName = null,
    )
}

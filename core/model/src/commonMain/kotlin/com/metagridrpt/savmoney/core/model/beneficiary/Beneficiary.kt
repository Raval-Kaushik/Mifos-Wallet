package com.metagridrpt.savmoney.core.model.beneficiary

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Beneficiary(
    val id: Long,
    val name: String,
    val officeName: String,
    val clientName: String,
    val accountType: AccountType,
    val accountNumber: String,
    val transferLimit: Int = 0,
) : Parcelable {

    @Serializable
    @Parcelize
    data class AccountType(
        val id: Int,
        val code: String,
        val value: String,
    ) : Parcelable
}

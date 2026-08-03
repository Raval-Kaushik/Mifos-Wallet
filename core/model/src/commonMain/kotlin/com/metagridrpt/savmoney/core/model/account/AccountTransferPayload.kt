package com.metagridrpt.savmoney.core.model.account

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class AccountTransferPayload(
    val fromOfficeId: Long,
    val fromClientId: Long,
    val fromAccountType: Long,
    val fromAccountId: Long,

    val toOfficeId: Long,
    val toClientId: Long,
    val toAccountType: Long,
    val toAccountId: Long,

    val transferAmount: String,
    val transferDescription: String,

    val locale: String,
    val dateFormat: String,
    val transferDate: String,
) : Parcelable

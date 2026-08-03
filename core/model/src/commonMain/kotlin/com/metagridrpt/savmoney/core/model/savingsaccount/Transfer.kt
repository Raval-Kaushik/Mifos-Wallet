package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class Transfer(
    val id: Long,
    val reversed: Boolean,
    val currency: Currency,
    val transferAmount: Double,
    val transferDate: List<Long>,
    val transferDescription: String,
) : Parcelable

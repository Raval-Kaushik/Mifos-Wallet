package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class PaymentType(
    val id: Int? = null,
    val name: String? = null,
    val isSystemDefined: Boolean,
) : Parcelable

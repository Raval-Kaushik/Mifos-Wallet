package com.metagridrpt.savmoney.core.model.kyc

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class KYCLevel2Details(
    val currentLevel: String,
) : Parcelable

package com.metagridrpt.savmoney.core.model.kyc

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class KYCLevel1Details(
    val firstName: String,
    val lastName: String,
    val addressLine1: String,
    val addressLine2: String,
    val mobileNo: String,
    val dob: String,
    val currentLevel: String,
) : Parcelable

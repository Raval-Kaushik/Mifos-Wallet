package com.metagridrpt.savmoney.core.model.client

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class UpdatedClient(
    val firstname: String,
    val lastname: String,
    val externalId: String,
    val mobileNo: String,
    val emailAddress: String,
) : Parcelable

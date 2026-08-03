package com.metagridrpt.savmoney.core.model.client

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class ClientAddress(
    val addressLine1: String,
    val addressLine2: String,
    val postalCode: String,
    val stateProvinceId: String,
    val countryId: String,
    val addressTypeId: Int = 805,
) : Parcelable

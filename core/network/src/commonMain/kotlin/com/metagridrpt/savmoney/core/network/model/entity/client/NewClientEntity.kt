package com.metagridrpt.savmoney.core.network.model.entity.client

import com.metagridrpt.savmoney.core.common.DateHelper
import kotlinx.serialization.Serializable

@Serializable
data class NewClientEntity(
    val firstname: String,
    val lastname: String,
    val externalId: String,
    val mobileNo: String,
    val address: Address,
    val savingsProductId: Int? = null,
    val officeId: Int,
    val legalFormId: Int,
    val active: Boolean,
    val dateFormat: String,
    val activationDate: String,
    val submittedOnDate: String,
    val locale: String,
) {
    constructor(
        firstname: String,
        lastname: String,
        externalId: String,
        mobileNo: String,
        address: Address,
        savingsProductId: Int,
    ) : this(
        firstname = firstname,
        lastname = lastname,
        externalId = externalId,
        mobileNo = mobileNo,
        address = address,
        savingsProductId = savingsProductId,
        officeId = 1,
        legalFormId = 1,
        active = false,
        dateFormat = DateHelper.SHORT_MONTH,
        activationDate = DateHelper.formattedShortDate,
        submittedOnDate = DateHelper.formattedShortDate,
        locale = "en_US",
    )
}

@Serializable
data class Address(
    val addressLine1: String,
    val addressLine2: String,
    val postalCode: String,
    val stateProvinceId: String,
    val countryId: String,
    val addressTypeId: Int = 805,
)

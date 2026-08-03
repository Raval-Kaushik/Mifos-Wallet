package com.metagridrpt.savmoney.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class ClientPreferences(
    val id: Long,
    val accountNo: String,
    val externalId: String,
    val active: Boolean,
    val activationDate: List<Long>,
    val firstname: String,
    val lastname: String,
    val displayName: String,
    val mobileNo: String,
    val emailAddress: String,
    val dateOfBirth: List<Long>,
    val isStaff: Boolean,
    val officeId: Long,
    val officeName: String,
    val savingsProductId: String,
    val savingsProductName: String,
    val savingsAccountId: Long,
) {
    companion object {
        val DEFAULT = ClientPreferences(
            id = 0L,
            accountNo = "",
            externalId = "",
            active = false,
            activationDate = emptyList(),
            firstname = "",
            lastname = "",
            displayName = "",
            mobileNo = "",
            emailAddress = "",
            dateOfBirth = emptyList(),
            isStaff = false,
            officeId = 0,
            officeName = "",
            savingsProductId = "",
            savingsProductName = "",
            savingsAccountId = 0,
        )
    }
}

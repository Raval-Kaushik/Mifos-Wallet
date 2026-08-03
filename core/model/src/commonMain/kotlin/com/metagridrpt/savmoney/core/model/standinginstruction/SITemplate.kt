package com.metagridrpt.savmoney.core.model.standinginstruction

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.model.savingsaccount.Currency
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class SITemplate(
    val fromOffice: FromOffice,
    val fromClient: FromClient,
    val fromAccountType: Option,
    val fromOfficeOptions: List<FromOfficeOption>,
    val fromClientOptions: List<FromClientOption>,
    val fromAccountTypeOptions: List<Option>,
    val fromAccountOptions: List<FromAccountOption>,
    val toOfficeOptions: List<FromOfficeOption>,
    val toAccountTypeOptions: List<Option>,
    val transferTypeOptions: List<Option>,
    val statusOptions: List<Option>,
    val instructionTypeOptions: List<Option>,
    val priorityOptions: List<Option>,
    val recurrenceTypeOptions: List<Option>,
    val recurrenceFrequencyOptions: List<Option>,
) : Parcelable {

    @Serializable
    @Parcelize
    data class Option(
        val id: Long,
        val code: String,
        val value: String,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class FromOffice(
        val id: Long,
        val name: String,
        val nameDecorated: String,
        val externalId: String,
        val openingDate: List<Long>,
        val hierarchy: String,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class FromClient(
        val id: Long,
        val accountNo: String,
        val externalId: String,
        val status: Option,
        val active: Boolean,
        val activationDate: List<Long>,
        val firstname: String,
        val lastname: String,
        val displayName: String,
        val mobileNo: String,
        val emailAddress: String? = null,
        val dateOfBirth: List<Long>? = null,
        val isStaff: Boolean,
        val officeId: Long,
        val officeName: String,
        val timeline: Timeline,
        val savingsProductName: String,
        val legalForm: Option,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class Timeline(
        val submittedOnDate: List<Long>,
        val activatedOnDate: List<Long>,
        val activatedByUsername: String,
        val activatedByFirstname: String,
        val activatedByLastname: String,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class FromOfficeOption(
        val id: Long,
        val name: String,
        val nameDecorated: String,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class FromClientOption(
        val id: Long,
        val displayName: String,
        val isStaff: Boolean,
        val officeId: Long,
        val officeName: String,
    ) : Parcelable

    @Serializable
    @Parcelize
    data class FromAccountOption(
        val id: Long,
        val accountNo: String,
        val clientId: Long,
        val clientName: String,
        val productId: Long,
        val productName: String,
        val fieldOfficerId: Long,
        val currency: Currency,
        val externalId: String?,
    ) : Parcelable
}

package com.metagridrpt.savmoney.core.network.model.entity.client

import kotlinx.serialization.Serializable

@Serializable
data class ClientEntity(
    val id: Long? = null,
    val accountNo: String? = null,
    val externalId: String? = null,
    val status: Status? = null,
    val active: Boolean = false,
    val activationDate: List<Long> = emptyList(),
    val firstname: String? = null,
    val lastname: String? = null,
    val displayName: String? = null,
    val mobileNo: String? = null,
    val emailAddress: String? = null,
    val dateOfBirth: List<Long> = emptyList(),
    val isStaff: Boolean? = null,
    val officeId: Long? = null,
    val officeName: String? = null,
    val timeline: ClientTimelineEntity? = null,
    val savingsProductId: String? = null,
    val savingsProductName: String? = null,
    val savingsAccountId: Long? = null,
    val legalForm: Status? = null,
)

@Serializable
data class ClientTimelineEntity(
    val submittedOnDate: List<Long> = emptyList(),
    val activatedOnDate: List<Long> = emptyList(),
    val activatedByUsername: String? = null,
    val activatedByFirstname: String? = null,
    val activatedByLastname: String? = null,
)

package com.metagridrpt.savmoney.core.model.client

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class Client(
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
    val timeline: com.metagridrpt.savmoney.core.model.client.ClientTimeline = com.metagridrpt.savmoney.core.model.client.ClientTimeline(),
    val status: ClientStatus = ClientStatus(),
    val legalForm: ClientStatus = ClientStatus(),
) : Parcelable

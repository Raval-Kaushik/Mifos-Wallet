package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Timeline(
    val submittedOnDate: List<Int> = emptyList(),
    val submittedByUsername: String = "",
    val submittedByFirstname: String = "",
    val submittedByLastname: String = "",
    val approvedOnDate: List<Int> = emptyList(),
    val approvedByUsername: String = "",
    val approvedByFirstname: String = "",
    val approvedByLastname: String = "",
    val activatedOnDate: List<Int> = emptyList(),
    val activatedByUsername: String = "",
    val activatedByFirstname: String = "",
    val activatedByLastname: String = "",
) : Parcelable

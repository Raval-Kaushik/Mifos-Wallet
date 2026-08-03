package com.metagridrpt.savmoney.core.network.model.entity

import kotlinx.serialization.Serializable

@Serializable
data class Timeline(
    val submittedOnDate: List<Int?> = ArrayList(),
    val submittedByUsername: String? = null,
    val submittedByFirstname: String? = null,
    val submittedByLastname: String? = null,
    val activatedOnDate: List<Int?> = ArrayList(),
    val activatedByUsername: String? = null,
    val activatedByFirstname: String? = null,
    val activatedByLastname: String? = null,
    val closedOnDate: List<Int?> = ArrayList(),
    val closedByUsername: String? = null,
    val closedByFirstname: String? = null,
    val closedByLastname: String? = null,
) {
    constructor() : this(
        submittedOnDate = ArrayList(),
        submittedByUsername = "",
        submittedByFirstname = "",
        submittedByLastname = "",
        activatedOnDate = ArrayList(),
        activatedByUsername = "",
        activatedByFirstname = "",
        activatedByLastname = "",
        closedOnDate = ArrayList(),
        closedByUsername = "",
        closedByFirstname = "",
        closedByLastname = "",
    )
}

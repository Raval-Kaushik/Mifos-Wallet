package com.metagridrpt.savmoney.core.model.account

import kotlinx.datetime.LocalDate

data class NewAccount(
    val clientId: Int,
    val productId: String? = null,
    val submittedOnDate: LocalDate? = null,
    val accountNo: String,
    val locale: String? = null,
    val dateFormat: String? = null,
)

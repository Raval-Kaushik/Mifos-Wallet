package com.metagridrpt.savmoney.core.model.account

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.model.savingsaccount.Currency
import com.metagridrpt.savmoney.core.model.savingsaccount.Status

@Parcelize
data class Account(
    val image: String = "",
    val name: String,
    val number: String,
    val balance: Double = 0.0,
    val id: Long = 0L,
    val productId: Long = 0L,
    val currency: Currency,
    val status: Status,
) : Parcelable

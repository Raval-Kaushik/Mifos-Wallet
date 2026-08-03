package com.metagridrpt.savmoney.core.model.bank

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class BankAccountDetails(
    val accountNo: String,
    val bankName: String?,
    val accountHolderName: String?,
    val branch: String?,
    val ifsc: String?,
    val type: String?,
    val isUpiEnabled: Boolean = false,
    val upiPin: String?,
) : Parcelable

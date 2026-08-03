package com.metagridrpt.savmoney.core.model.bank

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class Bank(
    val name: String,
    val image: Int,
    val bankType: BankType = BankType.OTHER,
) : Parcelable

enum class BankType {
    POPULAR,
    OTHER,
}

package com.metagridrpt.savmoney.core.model.utils

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class CurrencyCode(
    val countryName: String,
    val currencyCode: String,
    val currencySymbol: String,
) : Parcelable

fun List<CurrencyCode>.filterList(text: String): List<CurrencyCode> {
    return if (text.isNotEmpty()) {
        this.filter {
            it.countryName.contains(text, true) ||
                it.currencyCode.contains(text, true)
        }
    } else {
        this
    }
}

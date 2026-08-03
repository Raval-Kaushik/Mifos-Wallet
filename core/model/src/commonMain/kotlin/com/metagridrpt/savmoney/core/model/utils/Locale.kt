package com.metagridrpt.savmoney.core.model.utils

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class Locale(
    val countryName: String,
    val localName: String,
    val dominantName: String,
) : Parcelable

fun List<Locale>.filterLocales(filterText: String): List<Locale> {
    return if (filterText.isNotEmpty()) {
        this.filter {
            it.countryName.contains(filterText, true) ||
                it.localName.contains(filterText, true) ||
                it.dominantName.contains(filterText, true)
        }
    } else {
        this
    }
}

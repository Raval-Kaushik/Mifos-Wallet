package com.metagridrpt.savmoney.core.network.model.entity.client

import kotlinx.serialization.Serializable

@Serializable
data class Currency(
    val code: String? = null,
    val name: String? = null,
    val decimalPlaces: Int? = null,
    val displaySymbol: String? = null,
    val nameCode: String? = null,
    val displayLabel: String? = null,
) {
    constructor() : this(
        code = null,
        name = null,
        decimalPlaces = null,
        displaySymbol = null,
        nameCode = null,
        displayLabel = null,
    )
}

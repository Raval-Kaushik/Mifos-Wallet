package com.metagridrpt.savmoney.core.network.model.entity.signup

import kotlinx.serialization.Serializable

@Serializable
data class Country(
    val id: String,
    val sortname: String,
    val name: String,
)

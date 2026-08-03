package com.metagridrpt.savmoney.core.network.model.entity

import kotlinx.serialization.Serializable

@Serializable
data class Role(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null,
    val disabled: Boolean,
)

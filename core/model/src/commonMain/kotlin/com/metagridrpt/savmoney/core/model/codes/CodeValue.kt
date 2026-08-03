package com.metagridrpt.savmoney.core.model.codes

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CodeValue(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("position")
    val position: Int? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("active")
    val active: Boolean? = null,
    @SerialName("mandatory")
    val mandatory: Boolean? = null,
)

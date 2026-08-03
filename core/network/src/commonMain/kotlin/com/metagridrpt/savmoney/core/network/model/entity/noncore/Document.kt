package com.metagridrpt.savmoney.core.network.model.entity.noncore

import kotlinx.serialization.Serializable

@Serializable
data class Document(
    val id: Int = 0,
    val parentEntityType: String? = null,
    val parentEntityId: Int = 0,
    val name: String? = null,
    val fileName: String? = null,
    val size: Long = 0,
    val type: String? = null,
    val description: String? = null,
)

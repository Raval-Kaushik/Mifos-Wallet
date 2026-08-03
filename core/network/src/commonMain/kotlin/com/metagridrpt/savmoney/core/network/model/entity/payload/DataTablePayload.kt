package com.metagridrpt.savmoney.core.network.model.entity.payload

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonElement

@Serializable
data class DataTablePayload(
    @Transient
    val id: Int? = null,
    @Transient
    val clientCreationTime: Long? = null,
    @Transient
    val dataTableString: String? = null,
    val registeredTableName: String? = null,
    val applicationTableName: String? = null,
    val data: HashMap<String, JsonElement>? = null,
)

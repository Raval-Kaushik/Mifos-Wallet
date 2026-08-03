package com.metagridrpt.savmoney.core.network.model.entity.client

import kotlinx.serialization.Serializable

@Serializable
data class Status(
    val id: Int? = null,
    val code: String? = null,
    val value: String? = null,
) {
    constructor() : this(id = null, code = null, value = null)
}

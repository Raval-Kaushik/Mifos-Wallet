package com.metagridrpt.savmoney.core.network.model.entity.client

import kotlinx.serialization.Serializable

@Serializable
data class DepositTypeEntity(
    val id: Int? = null,
    val code: String? = null,
    val value: String? = null,
)

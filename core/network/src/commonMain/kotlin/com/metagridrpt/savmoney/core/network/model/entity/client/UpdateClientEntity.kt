package com.metagridrpt.savmoney.core.network.model.entity.client

import kotlinx.serialization.Serializable

@Serializable
data class UpdateClientEntity(
    val firstname: String,
    val lastname: String,
    val externalId: String,
    val mobileNo: String,
    val emailAddress: String,
)

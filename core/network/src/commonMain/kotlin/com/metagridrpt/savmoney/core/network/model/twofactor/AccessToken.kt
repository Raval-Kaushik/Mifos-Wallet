package com.metagridrpt.savmoney.core.network.model.twofactor

import kotlinx.serialization.Serializable

@Serializable
data class AccessToken(
    val token: String? = null,
    val validFrom: Long? = null,
    val validTo: Long? = null,
)

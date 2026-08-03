package com.metagridrpt.savmoney.core.network.model.entity.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserEntityClients(
    val clients: ArrayList<Int>,
)

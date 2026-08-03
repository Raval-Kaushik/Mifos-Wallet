package com.metagridrpt.savmoney.core.model.savingsaccount

import kotlinx.serialization.Serializable

@Serializable
data class BlockUnblockResponseEntity(
    val officeId: Long,
    val clientId: Long,
    val savingsId: Long,
    val resourceId: Long,
    val changes: ChangesEntity,
)

@Serializable
data class ChangesEntity(
    val subStatus: SubStatus,
)

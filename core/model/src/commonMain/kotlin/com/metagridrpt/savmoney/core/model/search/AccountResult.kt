package com.metagridrpt.savmoney.core.model.search

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class AccountResult(
    val entityId: Long,
    val entityAccountNo: String,
    val entityExternalId: String?,
    val entityName: String,
    val entityType: String,
    val parentId: Long,
    val parentName: String,
    val parentType: String,
    val subEntityType: String,
) : Parcelable

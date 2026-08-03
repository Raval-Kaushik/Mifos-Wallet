package com.metagridrpt.savmoney.core.model.notification

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class NotificationPayload(
    val totalFilteredRecords: Long,
    val pageItems: List<com.metagridrpt.savmoney.core.model.notification.Notification>,
) : Parcelable

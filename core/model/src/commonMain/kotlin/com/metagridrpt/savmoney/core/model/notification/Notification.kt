package com.metagridrpt.savmoney.core.model.notification

import com.metagridrpt.savmoney.core.common.DateHelper.toFormattedDateTime
import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class Notification(
    val id: Long,
    val objectType: String,
    val objectId: Long,
    val action: String,
    val actorId: Long,
    val content: String,
    val isRead: Boolean,
    val isSystemGenerated: Boolean,
    val createdAt: String,
) : Parcelable {
    @IgnoredOnParcel
    val formattedDate = createdAt.toFormattedDateTime()
}

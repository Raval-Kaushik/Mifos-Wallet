package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.notification.NotificationPayload
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface NotificationService {
    @GET("notifications/")
    fun fetchNotifications(@Query("isRead") isRead: Boolean): Flow<NotificationPayload>
}

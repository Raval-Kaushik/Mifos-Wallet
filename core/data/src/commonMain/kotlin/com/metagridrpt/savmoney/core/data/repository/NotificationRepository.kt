package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.notification.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun fetchNotifications(): Flow<DataState<List<Notification>>>

    /**
     * Register FCM token with the backend
     */
    suspend fun registerFcmToken(token: String): DataState<Boolean>

    /**
     * Force refresh notifications data
     */
    suspend fun refreshNotifications(): DataState<List<Notification>>

    /**
     * Register device with clientId and FCM token
     */
    suspend fun registerDevice(clientId: Long, token: String): DataState<Unit>
}

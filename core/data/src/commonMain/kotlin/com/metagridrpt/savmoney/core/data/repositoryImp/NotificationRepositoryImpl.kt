package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import com.metagridrpt.savmoney.core.model.notification.Notification
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.services.DeviceRegistrationRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class NotificationRepositoryImpl(
    private val apiManager: SelfServiceApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : NotificationRepository {
    override fun fetchNotifications(): Flow<DataState<List<Notification>>> {
        return apiManager.notificationApi
            .fetchNotifications(true)
            .map { it.pageItems }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun registerFcmToken(token: String): DataState<Boolean> =
        withContext(ioDispatcher) {
            try {
                // Call the API to register the FCM token with the backend
                // This is a placeholder implementation, replace with actual API call
                // apiManager.userApi.registerFcmToken(token)
                DataState.Success(true)
            } catch (e: Exception) {
                DataState.Error(e)
            }
        }

    override suspend fun refreshNotifications(): DataState<List<Notification>> =
        withContext(ioDispatcher) {
            try {
                // Force fetch notifications from API
                val result =
                    apiManager.notificationApi.fetchNotifications(true).map { it.pageItems }
                val notifications = result.first()
                DataState.Success(notifications)
            } catch (e: Exception) {
                DataState.Error(e)
            }
        }

    override suspend fun registerDevice(clientId: Long, token: String): DataState<Unit> =
        withContext(ioDispatcher) {
            try {
                val response = apiManager.registrationAPi.registerDevice(
                    DeviceRegistrationRequest(clientId = clientId, registrationId = token),
                )
                DataState.Success(response)
            } catch (e: Exception) {
                DataState.Error(e)
            }
        }
}

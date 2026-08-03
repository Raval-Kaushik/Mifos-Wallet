package com.metagridrpt.savmoney.feature.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import com.metagridrpt.savmoney.core.model.notification.Notification
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

internal class NotificationViewModel(
    repository: NotificationRepository,
) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val notificationUiState = repository.fetchNotifications().mapLatest { result ->
        when (result) {
            is DataState.Loading -> {
                NotificationUiState.Loading
            }

            is DataState.Error -> {
                val message = result.exception.message.toString()
                NotificationUiState.Error(message)
            }

            is DataState.Success -> {
                NotificationUiState.Success(result.data)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotificationUiState.Loading,
    )
}

internal sealed interface NotificationUiState {
    data object Loading : NotificationUiState
    data class Success(val notificationList: List<Notification>) : NotificationUiState
    data class Error(val message: String) : NotificationUiState
}

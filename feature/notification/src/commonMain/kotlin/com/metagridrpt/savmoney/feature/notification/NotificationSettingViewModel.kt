/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/mobile-wallet/blob/master/LICENSE.md
 */
package com.metagridrpt.savmoney.feature.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import com.metagridrpt.savmoney.core.model.notification.Notification
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class NotificationSettingViewModel(
    private val repository: NotificationRepository,
) : ViewModel() {
    // Current notification settings state
    private val _uiState =
        MutableStateFlow<NotificationSettingUiState>(NotificationSettingUiState.Loading)
    val uiState: StateFlow<NotificationSettingUiState> = _uiState.asStateFlow()

    // Notification categories that can be toggled
    private val _notificationSettings = MutableStateFlow(
        mapOf(
            "Transaction" to true,
        ),
    )
    val notificationSettings = _notificationSettings.asStateFlow()

    init {
        fetchNotifications()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchNotifications() {
        viewModelScope.launch {
            repository.fetchNotifications()
                .collect { state ->
                    when (state) {
                        is DataState.Success -> {
                            _uiState.update {
                                NotificationSettingUiState.Success(state.data)
                            }
                        }

                        is DataState.Loading -> {
                            _uiState.update { NotificationSettingUiState.Loading }
                        }

                        is DataState.Error -> {
                            _uiState.update {
                                NotificationSettingUiState.Error(
                                    state.exception.message ?: "Unknown error",
                                )
                            }
                        }
                    }
                }
        }
    }

    fun toggleNotificationSetting(category: String, enabled: Boolean) {
        _notificationSettings.update { currentSettings ->
            currentSettings.toMutableMap().apply {
                this[category] = enabled
            }
        }

        // In a real implementation, we would save this setting to a repository
        // For example:
        // viewModelScope.launch {
        //     repository.saveNotificationSetting(category, enabled)
        // }
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            when (val result = repository.refreshNotifications()) {
                is DataState.Success -> {
                    _uiState.update { NotificationSettingUiState.Success(result.data) }
                }

                is DataState.Error -> {
                    _uiState.update {
                        NotificationSettingUiState.Error(
                            result.exception.message ?: "Failed to refresh notifications",
                        )
                    }
                }

                else -> {}
            }
        }
    }
}

internal sealed interface NotificationSettingUiState {
    data object Loading : NotificationSettingUiState
    data class Success(val notificationList: List<Notification>) : NotificationSettingUiState
    data class Error(val message: String) : NotificationSettingUiState
}

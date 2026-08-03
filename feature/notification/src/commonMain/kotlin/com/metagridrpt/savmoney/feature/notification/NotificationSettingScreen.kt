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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.designsystem.component.MifosCard
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun NotificationSettingRoute(
    viewModel: NotificationSettingViewModel = koinViewModel(),
    onBackPressed: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val notificationSettings by viewModel.notificationSettings.collectAsState()

    MifosScaffold(
        backPress = onBackPressed,
        topBarTitle = "Notification Settings",
    ) { innerPadding ->
        NotificationSettingScreen(
            uiState = uiState,
            notificationSettings = notificationSettings,
            onToggleNotification = viewModel::toggleNotificationSetting,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
internal fun NotificationSettingScreen(
    uiState: NotificationSettingUiState,
    notificationSettings: Map<String, Boolean>,
    onToggleNotification: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "Manage which notifications you want to receive",
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        item {
            MifosCard(
                elevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Notification",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )

                    notificationSettings.entries.forEachIndexed { index, entry ->
                        NotificationCategoryItem(
                            category = entry.key,
                            isEnabled = entry.value,
                            onToggleChange = { onToggleNotification(entry.key, it) },
                        )
                        if (index < notificationSettings.size - 1) {
                            Divider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                        }
                    }
                }
            }
        }

        when (uiState) {
            is NotificationSettingUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            is NotificationSettingUiState.Error -> {
                item {
                    MifosCard(
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Text(
                            text = "Error: ${uiState.message}",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        )
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun NotificationCategoryItem(
    category: String,
    isEnabled: Boolean,
    onToggleChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Receive $category notifications",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggleChange,
            thumbContent = {
                if (isEnabled) {
                    androidx.compose.material3.Icon(
                        imageVector = MifosIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.padding(2.dp),
                    )
                }
            },
        )
    }
}

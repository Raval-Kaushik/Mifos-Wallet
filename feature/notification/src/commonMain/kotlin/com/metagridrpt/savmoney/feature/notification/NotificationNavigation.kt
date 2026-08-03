package com.metagridrpt.savmoney.feature.notification

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import org.koin.compose.viewmodel.koinViewModel

const val NOTIFICATION_ROUTE = "notification_route"
const val NOTIFICATION_SETTINGS_ROUTE = "notification_settings_route"

fun NavGraphBuilder.notificationScreen(
    navigateBack: () -> Unit,
) {
    composableWithSlideTransitions(NOTIFICATION_ROUTE) {
        NotificationScreen(
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.notificationSettingsScreen(
    navigateBack: () -> Unit,
) {
    composableWithSlideTransitions(NOTIFICATION_SETTINGS_ROUTE) {
        NotificationSettingRoute(
            viewModel = koinViewModel(),
            onBackPressed = navigateBack,
        )
    }
}

fun NavController.navigateToNotification(navOptions: NavOptions? = null) {
    navigate(NOTIFICATION_ROUTE, navOptions)
}

fun NavController.navigateToNotificationSettings(navOptions: NavOptions? = null) {
    navigate(NOTIFICATION_SETTINGS_ROUTE, navOptions)
}

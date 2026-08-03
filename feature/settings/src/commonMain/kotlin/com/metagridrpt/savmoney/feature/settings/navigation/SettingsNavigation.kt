package com.metagridrpt.savmoney.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.settings.SettingsScreenRoute

const val SETTINGS_ROUTE = "settings_route"

fun NavController.navigateToSettings(navOptions: NavOptions? = null) {
    this.navigate(SETTINGS_ROUTE, navOptions)
}

fun NavGraphBuilder.settingsScreen(
    onBackPress: () -> Unit,
    onLogout: () -> Unit,
    onChangePasscode: () -> Unit,
    navigateToEditPasswordScreen: () -> Unit,
    navigateToFaqScreen: () -> Unit,
    navigateToNotificationSettings: () -> Unit,
    navigateToDisableReasonScreen: (Long, Long) -> Unit,
) {
    composableWithSlideTransitions(route = SETTINGS_ROUTE) {
        SettingsScreenRoute(
            backPress = onBackPress,
            onEditPassword = navigateToEditPasswordScreen,
            onLogout = onLogout,
            onChangePasscode = onChangePasscode,
            navigateToFaqScreen = navigateToFaqScreen,
            navigateToNotificationSettings = navigateToNotificationSettings,
            navigateToDisableReasonScreen = navigateToDisableReasonScreen,
        )
    }
}

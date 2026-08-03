package com.metagridrpt.savmoney.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.feature.auth.login.LoginScreen

const val LOGIN_ROUTE = "login_route"

fun NavGraphBuilder.loginScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPasscodeScreen: () -> Unit,
    onNavigateToSignupScreen: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onRegisterDevice: (clientId: String) -> Unit,
    onUpdateDeviceId: (deviceId: String) -> Unit,
) {
    composable(
        route = "$LOGIN_ROUTE?username={username}",
        arguments = listOf(
            navArgument("username") {
                type = NavType.StringType
                defaultValue = ""
            },
        ),
    ) {
        LoginScreen(
            onNavigateBack = onNavigateBack,
            navigateToPasscodeScreen = onNavigateToPasscodeScreen,
            navigateToSignupScreen = onNavigateToSignupScreen,
            navigateToForgotPassword = onNavigateToForgotPassword,
            onRegisterDevice = onRegisterDevice,
            onUpdateDeviceId = onUpdateDeviceId,
        )
    }
}

fun NavController.navigateToLogin(username: String = "") {
    this.navigate("$LOGIN_ROUTE?username=$username")
}

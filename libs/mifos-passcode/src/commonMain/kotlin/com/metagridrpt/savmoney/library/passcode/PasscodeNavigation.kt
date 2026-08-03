package com.metagridrpt.savmoney.library.passcode

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

const val PASSCODE_SCREEN = "passcode_screen"
const val MODE_PARAM = "mode"
const val MODE_VERIFY = "verify"
const val MODE_CREATE = "create"
const val MODE_CHANGE = "change"

fun NavGraphBuilder.passcodeRoute(
    onForgotButton: () -> Unit,
    onSkipButton: () -> Unit,
    onPasscodeConfirm: (String) -> Unit,
    onPasscodeRejected: () -> Unit,
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
) {
    composable(
        route = "$PASSCODE_SCREEN?$MODE_PARAM={$MODE_PARAM}",
        arguments = listOf(
            navArgument(MODE_PARAM) {
                defaultValue = MODE_VERIFY
            },
        ),
    ) {
        val mode = it.arguments?.getString(MODE_PARAM) ?: MODE_VERIFY
        PasscodeScreen(
            mode = mode,
            onForgotButton = onForgotButton,
            onSkipButton = onSkipButton,
            onPasscodeConfirm = onPasscodeConfirm,
            onPasscodeRejected = onPasscodeRejected,
            isBiometricAvailable = isBiometricAvailable,
            onBiometricAuthRequest = onBiometricAuthRequest,
            canUseBiometric = canUseBiometric,
            isBiometricEnabled = isBiometricEnabled,
        )
    }
}

fun NavController.navigateToPasscodeScreen(
    mode: String = MODE_VERIFY,
    options: NavOptions? = null,
) {
    navigate("$PASSCODE_SCREEN?$MODE_PARAM=$mode", options)
}

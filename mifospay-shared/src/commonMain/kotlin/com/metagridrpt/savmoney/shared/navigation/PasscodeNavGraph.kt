package com.metagridrpt.savmoney.shared.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navOptions
import androidx.navigation.navigation
import com.metagridrpt.savmoney.library.passcode.PASSCODE_SCREEN
import com.metagridrpt.savmoney.library.passcode.passcodeRoute

internal fun NavGraphBuilder.passcodeNavGraph(
    navController: NavController,
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
) {
    navigation(
        route = MifosNavGraph.PASSCODE_GRAPH,
        startDestination = "$PASSCODE_SCREEN?mode=verify",
    ) {
        passcodeRoute(
            onForgotButton = {
                navController.popBackStack()
                navController.navigateToMainGraph()
            },
            onSkipButton = {
                navController.popBackStack()
                navController.navigateToMainGraph()
            },
            onPasscodeConfirm = {
                navController.popBackStack()
                navController.navigateToMainGraph()
            },
            onPasscodeRejected = {
                navController.popBackStack()
                navController.navigateToMainGraph()
            },
            isBiometricAvailable = isBiometricAvailable,
            onBiometricAuthRequest = onBiometricAuthRequest,
            canUseBiometric = canUseBiometric,
            isBiometricEnabled = isBiometricEnabled,
        )
    }
}

fun NavController.navigateToMainGraph() {
    val options = navOptions {
        // Pop up to the start destination of the graph to
        // avoid building up a large stack of destinations
        // on the back stack as users select items
        popUpTo(graph.findStartDestination().id) {
            saveState = false
        }
        // Avoid multiple copies of the same destination when
        // reselecting the same item
        launchSingleTop = true
        // Restore state when reselecting a previously selected item
        restoreState = false
    }

    navigate(MifosNavGraph.MAIN_GRAPH, options)
}

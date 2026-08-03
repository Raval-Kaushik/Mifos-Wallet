package com.metagridrpt.savmoney.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import com.metagridrpt.savmoney.shared.ui.MifosApp

@Composable
internal fun RootNavGraph(
    networkMonitor: NetworkMonitor,
    timeZoneMonitor: TimeZoneMonitor,
    navHostController: NavHostController,
    startDestination: String,
    onClickLogout: () -> Unit,
    modifier: Modifier = Modifier,
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
    onRegisterDevice: (clientId: String) -> Unit,
) {
    // Expose navController to MainActivity for biometric popBackStack
    (navHostController as? androidx.navigation.NavController)?.let { nc ->
        // If a setter is provided, call it (handled in MifosPayApp)
        // This is a no-op here, but kept for clarity
    }
    NavHost(
        navController = navHostController,
        startDestination = startDestination,
        route = MifosNavGraph.ROOT_GRAPH,
        modifier = modifier,
    ) {
        loginNavGraph(navHostController, onRegisterDevice)

        passcodeNavGraph(
            navController = navHostController,
            isBiometricAvailable = isBiometricAvailable,
            onBiometricAuthRequest = onBiometricAuthRequest,
            canUseBiometric = canUseBiometric,
            isBiometricEnabled = isBiometricEnabled,
        )

        composable(MifosNavGraph.MAIN_GRAPH) {
            MifosApp(
                networkMonitor = networkMonitor,
                timeZoneMonitor = timeZoneMonitor,
                onClickLogout = onClickLogout,
                isBiometricAvailable = isBiometricAvailable,
                onBiometricAuthRequest = onBiometricAuthRequest,
            )
        }
    }
}

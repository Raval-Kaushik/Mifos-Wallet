package com.metagridrpt.savmoney.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import com.metagridrpt.savmoney.core.designsystem.theme.MifosTheme
import com.metagridrpt.savmoney.shared.MainUiState.Success
import com.metagridrpt.savmoney.shared.navigation.MifosNavGraph.LOGIN_GRAPH
import com.metagridrpt.savmoney.shared.navigation.MifosNavGraph.PASSCODE_GRAPH
import com.metagridrpt.savmoney.shared.navigation.RootNavGraph
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MifosPaySharedApp(
    modifier: Modifier = Modifier,
    networkMonitor: NetworkMonitor = koinInject(),
    timeZoneMonitor: TimeZoneMonitor = koinInject(),
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
    navControllerSetter: ((androidx.navigation.NavController) -> Unit)? = null,
    onRegisterDevice: (clientId: String) -> Unit = {},
    onLogoutDevice: ((userId: String) -> Unit)? = null,
) {
    MifosPayApp(
        modifier = modifier,
        networkMonitor = networkMonitor,
        timeZoneMonitor = timeZoneMonitor,
        isBiometricAvailable = isBiometricAvailable,
        onBiometricAuthRequest = onBiometricAuthRequest,
        canUseBiometric = canUseBiometric,
        isBiometricEnabled = isBiometricEnabled,
        navControllerSetter = navControllerSetter,
        onRegisterDevice = onRegisterDevice,
        onLogoutDevice = onLogoutDevice,
    )
}

@Composable
private fun MifosPayApp(
    modifier: Modifier = Modifier,
    networkMonitor: NetworkMonitor,
    timeZoneMonitor: TimeZoneMonitor,
    viewModel: MifosPayViewModel = koinViewModel(),
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
    navControllerSetter: ((androidx.navigation.NavController) -> Unit)? = null,
    onRegisterDevice: (clientId: String) -> Unit = {},
    onLogoutDevice: ((userId: String) -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    navControllerSetter?.invoke(navController)

    val navDestination = when (uiState) {
        is MainUiState.Loading -> LOGIN_GRAPH
        is Success -> if ((uiState as Success).userData.authenticated) {
            PASSCODE_GRAPH
        } else {
            LOGIN_GRAPH
        }
    }

    MifosTheme {
        RootNavGraph(
            networkMonitor = networkMonitor,
            timeZoneMonitor = timeZoneMonitor,
            navHostController = navController,
            startDestination = navDestination,
            modifier = modifier,
            isBiometricAvailable = isBiometricAvailable,
            onBiometricAuthRequest = onBiometricAuthRequest,
            canUseBiometric = canUseBiometric,
            isBiometricEnabled = isBiometricEnabled,
            onClickLogout = {
                // Get current user data before logout
                val currentUserData = (uiState as? Success)?.userData
                currentUserData?.let {
                    // Call platform-specific device cleanup
                    onLogoutDevice?.invoke(it.userId.toString())
                }

                viewModel.logOut()
                navController.navigate(LOGIN_GRAPH) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                }
            },
            onRegisterDevice = onRegisterDevice,
        )
    }
}

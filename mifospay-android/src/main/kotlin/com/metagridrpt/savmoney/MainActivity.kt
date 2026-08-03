package com.metagridrpt.savmoney

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getMainExecutor
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.metagridrpt.savmoney.core.data.repository.NotificationRepository
import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.designsystem.component.BasicDialogState
import com.metagridrpt.savmoney.core.designsystem.component.MifosBasicDialog
import com.metagridrpt.savmoney.core.ui.utils.ShareUtils
import com.metagridrpt.savmoney.shared.MainUiState
import com.metagridrpt.savmoney.shared.MifosPaySharedApp
import com.metagridrpt.savmoney.shared.MifosPayViewModel
import com.metagridrpt.savmoney.shared.navigation.MifosNavGraph
import com.metagridrpt.savmoney.utils.SessionManager
import com.metagridrpt.savmoney.utils.SessionManager.ObserveSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {
    private val networkMonitor: NetworkMonitor by inject()
    private val timeZoneMonitor: TimeZoneMonitor by inject()
    private val viewModel: MifosPayViewModel by viewModel()
    private val notificationRepository: NotificationRepository by inject()
    private val userPreferencesRepository: UserPreferencesRepository by inject()
    private val simPrefsName = "sim_prefs"
    private val prefIccidSlot1 = "icc_id_sim1"
    private var simDialogShown = false
    private var developerDialogHandled = false
    private var simDialogState by mutableStateOf<BasicDialogState>(BasicDialogState.Hidden)
    var developerOptionsDialogState by mutableStateOf<BasicDialogState>(BasicDialogState.Hidden)

    private var rootedDeviceDialogState by mutableStateOf<BasicDialogState>(BasicDialogState.Hidden)

    private lateinit var notificationPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>
    private lateinit var simPermissionLauncher: androidx.activity.result.ActivityResultLauncher<String>
    private lateinit var biometricSetup: BiometricSetup

    private var isBiometricEnabled by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val splashScreen = installSplashScreen()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()

        var uiState: MainUiState by mutableStateOf(MainUiState.Loading)

        registerPermissionLaunchers()
        requestNotificationPermissionIfNeeded()
        handleNotificationOpenIfNeeded(intent)
        observeUiState { uiState = it }
        splashScreen.setKeepOnScreenCondition { uiState is MainUiState.Loading }
        ShareUtils.setActivityProvider { return@setActivityProvider this }

        // Collect biometric enabled state from preferences
        lifecycleScope.launch {
            userPreferencesRepository.isBiometricEnabled
                .onEach { enabled ->
                    isBiometricEnabled = enabled
                }
                .collect()
        }

        biometricSetup = setupBiometric()
        setComposeContent(
            biometricSetup.isBiometricAvailable,
            biometricSetup.onBiometricAuthRequest,
            { navController -> biometricSetup.navControllerRef = navController },
        )
    }

    private fun registerPermissionLaunchers() {
        notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { /* Permission granted or not, FCM will still work as expected */ }
        simPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { isGranted: Boolean ->
            if (isGranted) {
                //checkSimStatus()
            } else {
                showSimPermissionDeniedDialog()
            }
        }
    }

    private fun observeUiState(onState: (MainUiState) -> Unit) {
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState
                    .onEach { onState(it) }
                    .collect()
            }
        }
    }

    private data class BiometricSetup(
        val isBiometricAvailable: Boolean,
        var onBiometricAuthRequest: () -> Boolean,
        var navControllerRef: androidx.navigation.NavController? = null,
    )

    private fun setupBiometric(): BiometricSetup {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
        val biometricManager = BiometricManager.from(this)
        val canAuthenticate = biometricManager.canAuthenticate(authenticators)
        val isBiometricAvailable =
            canAuthenticate != BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE &&
                    canAuthenticate != BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE
        val biometricSetup = BiometricSetup(
            isBiometricAvailable,
            onBiometricAuthRequest = { false },
            navControllerRef = null,
        )
        val biometricPrompt = BiometricPrompt(
            this,
            getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    biometricSetup.navControllerRef?.let { navController ->
                        navController.popBackStack()
                        val options = navOptions {
                            popUpTo(navController.graph.findStartDestination().id)
                            launchSingleTop = true
                            restoreState = false
                        }
                        navController.navigate(MifosNavGraph.MAIN_GRAPH, options)
                    }
                }
            },
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("savMoney")
            .setSubtitle("Authenticate to continue")
            .setAllowedAuthenticators(authenticators)
            .setNegativeButtonText("Cancel")
            .build()
        biometricSetup.onBiometricAuthRequest = {
            if (simDialogState is BasicDialogState.Shown || developerOptionsDialogState is BasicDialogState.Shown) {
                false
            } else {
                val result = biometricManager.canAuthenticate(authenticators)
                val errorMsg = getBiometricErrorMsg(result)
                if (result == BiometricManager.BIOMETRIC_SUCCESS) {
                    biometricPrompt.authenticate(promptInfo)
                    true
                } else if (errorMsg != null && errorMsg != "false") {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            errorMsg.toString(),
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                    false
                } else {
                    false
                }
            }
        }
        return biometricSetup
    }

    private fun getBiometricErrorMsg(
        result: Int,
    ): String? {
        return when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> null
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                "Biometric hardware is unavailable. Please try again later."

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(
                            Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                            BiometricManager.Authenticators.BIOMETRIC_STRONG,
                        )
                    }
                    startActivity(enrollIntent)
                } else {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Biometric enrollment not supported on this Android version.",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
                "false"
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                "No biometric hardware found on this device."

            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
                "A security update is required to use biometrics."

            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED ->
                "Biometric authentication is not supported on this device."

            BiometricManager.BIOMETRIC_STATUS_UNKNOWN ->
                "Biometric status unknown."

            else ->
                "No biometrics enrolled or available (code: $result)"
        }
    }

    private fun setComposeContent(
        isBiometricAvailable: Boolean,
        onBiometricAuthRequest: () -> Boolean,
        navControllerSetter: (androidx.navigation.NavController) -> Unit,
    ) {
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Add session monitoring if user is authenticated
            val successState = uiState as? MainUiState.Success
            if (successState != null && successState.userData.authenticated) {
                // Register device ID immediately when user is authenticated
                LaunchedEffect(successState.userData.userId) {
                    // Add small delay to ensure Firebase Auth is fully initialized
                    delay(800)

                    // Register device ID to make this the active device
                    SessionManager.setActiveDevice(
                        successState.userData.userId.toString(),
                        this@MainActivity,
                    )
                }

                ObserveSession(userId = successState.userData.userId.toString()) {
                    // This implements automatic logout for multi-device session management

                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "You have been logged out because this account was accessed from another device.",
                            Toast.LENGTH_LONG,
                        ).show()
                    }

                    viewModel.logOut()

                    runOnUiThread {
                        try {
                            // Use navController to navigate to login and clear navigation stack
                            biometricSetup.navControllerRef?.let { navController ->
                                navController.navigate(MifosNavGraph.LOGIN_GRAPH) {
                                    popUpTo(navController.graph.id) {
                                        inclusive = true
                                    }
                                }
                            } ?: run {
                                finishAffinity()
                            }
                        } catch (e: Exception) {
                            finishAffinity()
                        }
                    }
                }
            }

            MifosPaySharedApp(
                networkMonitor = networkMonitor,
                timeZoneMonitor = timeZoneMonitor,
                isBiometricAvailable = isBiometricAvailable,
                onBiometricAuthRequest = { onBiometricAuthRequest() },
                canUseBiometric = canUseBiometric(),
                isBiometricEnabled = isBiometricEnabled,
                navControllerSetter = navControllerSetter,
                onRegisterDevice = { clientId ->
                    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val token = task.result
                            lifecycleScope.launch {
                                notificationRepository.registerDevice(clientId.toLong(), token)
                            }
                        }
                    }
                },
                onLogoutDevice = { userId ->
                    // SessionManager.clearActiveDevice(userId, this@MainActivity)
                },
            )
            MifosBasicDialog(
                visibilityState = developerOptionsDialogState,
                onConfirm = {
                    developerOptionsDialogState = BasicDialogState.Hidden
                    developerDialogHandled = false
                    try {
                        startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                    } catch (e: Exception) {
                        startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                },
                onDismissRequest = {
                    developerOptionsDialogState = BasicDialogState.Hidden
                    developerDialogHandled = false
                    finish()
                },
                dismissOnClickOutside = false,
            )

            MifosBasicDialog(
                visibilityState = simDialogState,
                onConfirm = {
                    simDialogShown = false
                    simDialogState = BasicDialogState.Hidden
                    // Go to settings or handle permission retry
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                },
                onDismissRequest = {
                    simDialogShown = false
                    simDialogState = BasicDialogState.Hidden
                    finish()
                },
                dismissOnClickOutside = false,
            )

            // Show rooted device dialog if needed
            if (rootedDeviceDialogState is BasicDialogState.Shown) {
                MifosBasicDialog(
                    visibilityState = rootedDeviceDialogState,
                    onDismissRequest = {
                        rootedDeviceDialogState = BasicDialogState.Hidden
                        finish()
                    },
                    dismissOnClickOutside = false,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle notification click when app is already running
        handleNotificationOpenIfNeeded(intent)
    }

    private fun handleNotificationOpenIfNeeded(intent: Intent?) {
        // Check if app was opened from a notification
        if (intent?.hasExtra("notification_id") == true) {
            val notificationId = intent.getLongExtra("notification_id", -1L)
            if (notificationId != -1L) {
                // Refresh notifications to ensure we have the latest data
                lifecycleScope.launch {
                    notificationRepository.refreshNotifications()
                    // Note: We need to navigate to notifications screen
                    // Navigation will be handled by the app's navigation system
                    // For now, refresh is enough as the navigation would be
                    // app-specific based on the navigation architecture
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotificationPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasNotificationPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun requestSimPermissionIfNeeded() {
        // Defer SIM permission check if developer options not handled yet
        if (!developerDialogHandled) return

        val hasSimPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasSimPermission) {
            simPermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
        } else {
            //checkSimStatus()
        }
    }

    override fun onResume() {
        super.onResume()
        // simDialogShown = false
        val devOptionsEnabled = Settings.Global.getInt(
            contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0,
        ) == 1

        if (devOptionsEnabled) {
            // Show dialog again if they didn't disable
            developerDialogHandled = false
            if (developerOptionsDialogState !is BasicDialogState.Shown) {
                 showDeveloperOptionsDialog()
            }
            return
        }

        // Developer Options now disabled
        if (!developerDialogHandled) {
            developerDialogHandled = true // First time since disabling
        }

        // Now continue with SIM check
        val hasSimPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

        if (hasSimPermission) {
            //checkSimStatus()
        } else {
            requestSimPermissionIfNeeded()
        }
    }

    @Suppress("MissingPermission")
    private fun checkSimStatus(): Boolean {
        val subscriptionManager = getSystemService(SubscriptionManager::class.java)
        val telephonyManager = getSystemService(TELEPHONY_SERVICE) as TelephonyManager

        val subscriptions = subscriptionManager.activeSubscriptionInfoList
        val simIssueMessage: String? = when {
            subscriptions.isNullOrEmpty() -> "No active SIM found."
            subscriptions.find { it.simSlotIndex == 0 } == null -> "SIM 1 is not active or disabled."
            else -> {
                val simSlot1 = subscriptions.first { it.simSlotIndex == 0 }
                val currentIccid = simSlot1.iccId
                val prefs = getSharedPreferences(simPrefsName, MODE_PRIVATE)
                val savedIccid = prefs.getString(prefIccidSlot1, null)

                if (savedIccid == null) {
                    prefs.edit().putString(prefIccidSlot1, currentIccid).apply()
                    null
                } else if (savedIccid != currentIccid) {
                    "SIM 1 has been changed (possible SIM swap)."
                } else {
                    val tmForSim1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        telephonyManager.createForSubscriptionId(simSlot1.subscriptionId)
                    } else {
                        telephonyManager
                    }

                    when (tmForSim1.simState) {
                        TelephonyManager.SIM_STATE_ABSENT -> "SIM 1 is absent."
                        TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "SIM 1 is network locked."
                        TelephonyManager.SIM_STATE_PIN_REQUIRED -> "SIM 1 requires PIN."
                        TelephonyManager.SIM_STATE_PUK_REQUIRED -> "SIM 1 requires PUK."
                        TelephonyManager.SIM_STATE_UNKNOWN -> "SIM 1 state unknown."
                        else -> null // SIM is OK
                    }
                }
            }
        }

        simIssueMessage?.let { showSimBlockedDialog(it) }
        return simIssueMessage == null
    }

    private fun canUseBiometric(): Boolean {
        val hasSimPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
        return hasSimPermission && developerDialogHandled
    }

    private fun showSimBlockedDialog(message: String) {
        if (simDialogShown || !developerDialogHandled) return
        simDialogShown = true
        simDialogState = BasicDialogState.Shown(
            title = "SIM Issue Detected",
            message = message,
        )
    }

    private fun showSimPermissionDeniedDialog() {
        if (!developerDialogHandled) return
        simDialogState = BasicDialogState.Shown(
            title = "Permission Required",
            message = "This app cannot run without SIM access permission.",
        )
    }

    fun showDeveloperOptionsDialog() {
        developerOptionsDialogState = BasicDialogState.Shown(
            title = "Developer Options Detected",
            message = getString(R.string.this_app_cannot_run_with_developer_options),
            confirmText = "Go to Settings",
            dismissText = "Exit App",
        )
    }

    fun showRootedDeviceDialog() {
        rootedDeviceDialogState = BasicDialogState.Shown(
            title = getString(R.string.rooted_device_title),
            message = getString(R.string.rooted_device_error),
        )
    }
}

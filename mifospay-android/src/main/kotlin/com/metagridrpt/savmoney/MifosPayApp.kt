package com.metagridrpt.savmoney

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.provider.Settings
import com.google.firebase.FirebaseApp
import com.metagridrpt.savmoney.core.common.utils.AndroidAESEncryption
import com.metagridrpt.savmoney.core.network.initializeNetworkClient
import com.metagridrpt.savmoney.security.RootDetection
import com.metagridrpt.savmoney.shared.di.KoinModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.core.context.GlobalContext.startKoin

class MifosPayApp : Application(), KoinComponent {

    override fun onCreate() {
        super.onCreate()

        // Initialize the network client with application context
        initializeNetworkClient(this)

        startKoin {
            androidContext(this@MifosPayApp)
            androidLogger()
            modules(KoinModules.allModules)
        }

        // Initialize AndroidAESEncryption
        AndroidAESEncryption.initialize(this)

        // Register activity lifecycle callbacks to check developer options and rooted device
        registerActivityLifecycleCallbacks(
            object : EmptyActivityLifecycleCallbacks {
                override fun onActivityResumed(activity: Activity) {
                    checkDeveloperOptions(activity)
                    checkRootedDevice(activity)
                }
            },
        )

        // Initialize Firebase and FCM
        initializeFirebase()
    }

    private fun checkDeveloperOptions(activity: Activity) {
        if (Settings.Global.getInt(
                activity.contentResolver,
                Settings
                    .Global.DEVELOPMENT_SETTINGS_ENABLED,
                0,
            ) == 1
        ) {
            if (activity is MainActivity) {
                activity.runOnUiThread {
                    activity.showDeveloperOptionsDialog()
                }
            }
        }
    }

    private fun checkRootedDevice(activity: Activity) {
        // Check if device is rooted using the improved detection methods
        if (RootDetection.isDeviceRooted(activity)) {
            // Show dialog when device is rooted
            if (activity is MainActivity) {
                activity.showRootedDeviceDialog()
            }
        }
    }

    private fun initializeFirebase() {
        // Initialize Firebase app
        FirebaseApp.initializeApp(this)
    }

    /**
     * Empty implementation of ActivityLifecycleCallbacks to simplify usage
     */
    private interface EmptyActivityLifecycleCallbacks : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, bundle: Bundle?) {}
        override fun onActivityStarted(activity: Activity) {}
        override fun onActivityResumed(activity: Activity) {}
        override fun onActivityPaused(activity: Activity) {}
        override fun onActivityStopped(activity: Activity) {}
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
        override fun onActivityDestroyed(activity: Activity) {}
    }
}

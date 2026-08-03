package com.metagridrpt.savmoney.security

import android.content.Context
import android.os.Build
import co.touchlab.kermit.Logger
import java.io.File

/**
 * Utility class to detect if the device is rooted
 */
object RootDetection {

    /**
     * Checks if the device is rooted using multiple detection methods, with Context for package checks
     * @param context Application context
     * @return true if device is rooted, false otherwise
     */
    fun isDeviceRooted(context: Context): Boolean {
        return checkRootMethod1() || checkRootMethod2(context) || checkRootMethod3() || checkRootMethod4()
    }

    /**
     * Check for common root binaries
     */
    private fun checkRootMethod1(): Boolean {
        val paths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/su",
            "/system/bin/.ext/.su",
            "/system/usr/we-need-root/su",
            "/system/app/Superuser.apk",
            "/system/app/SuperSU.apk",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
        )

        for (path in paths) {
            if (File(path).exists()) return true
        }
        return false
    }

    /**
     * Check for root apps using package manager (requires Context)
     */
    private fun checkRootMethod2(context: Context): Boolean {
        val rootApps = arrayOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.topjohnwu.magisk",
        )

        try {
            val pm = context.packageManager
            for (packageName in rootApps) {
                try {
                    pm.getPackageInfo(packageName, 0)
                    return true
                } catch (e: Exception) {
                    // Package not found, continue checking
                }
            }
        } catch (e: Exception) {
            Logger.d("Error checking for root apps", e)
        }

        return false
    }

    /**
     * Check for root apps using rough detection method (fallback when no Context is available)
     */
    private fun checkRootMethod2(): Boolean {
        val rootApps = arrayOf(
            "eu.chainfire.supersu",
            "com.noshufou.android.su",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.topjohnwu.magisk",
        )

        return try {
            for (app in rootApps) {
                if (isPackageInstalled(app)) return true
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Check if test-keys are used (typically indicative of a development/modified build)
     */
    private fun checkRootMethod3(): Boolean {
        val buildTags = Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }

    /**
     * Try executing "su" command
     */
    private fun checkRootMethod4(): Boolean {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val exitValue = process.waitFor()
            exitValue == 0
        } catch (e: Exception) {
            false
        } finally {
            process?.destroy()
        }
    }

    /**
     * Check if a package is installed on the device
     */
    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("which", packageName))
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }
}
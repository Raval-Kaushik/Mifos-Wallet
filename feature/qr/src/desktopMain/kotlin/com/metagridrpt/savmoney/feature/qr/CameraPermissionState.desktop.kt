package com.metagridrpt.savmoney.feature.qr

import androidx.compose.runtime.Composable
import com.metagridrpt.savmoney.feature.qr.CameraPermissionState
import com.metagridrpt.savmoney.feature.qr.CameraPermissionStatus

@Composable
actual fun rememberCameraPermissionState(): CameraPermissionState {
    return object : CameraPermissionState {
        override val status: CameraPermissionStatus
            get() = CameraPermissionStatus.Granted

        override fun requestCameraPermission() {
            println("Camera permission requested isn't supported on desktop yet.")
        }

        override fun goToSettings() {
            println("Go to settings isn't supported on desktop yet.")
        }
    }
}

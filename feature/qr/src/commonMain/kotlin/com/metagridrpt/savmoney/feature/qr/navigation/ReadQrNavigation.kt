package com.metagridrpt.savmoney.feature.qr.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.qr.ScanQrCodeScreen

const val SCAN_QR_ROUTE = "read_qr_route"

fun NavController.navigateToScanQr(navOptions: NavOptions? = null) =
    navigate(SCAN_QR_ROUTE, navOptions)

fun NavGraphBuilder.scanQrScreen(
    navigateBack: () -> Unit,
    navigateToSendScreen: (String) -> Unit,
) {
    composableWithSlideTransitions(route = SCAN_QR_ROUTE) {
        ScanQrCodeScreen(
            navigateBack = navigateBack,
            navigateToSendScreen = navigateToSendScreen,
        )
    }
}

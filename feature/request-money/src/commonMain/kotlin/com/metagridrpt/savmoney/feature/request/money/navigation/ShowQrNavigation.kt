package com.metagridrpt.savmoney.feature.request.money.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.request.money.ShowQrScreen

const val SHOW_QR_ROUTE = "show_qr_route"

fun NavGraphBuilder.showQrScreen(
    navigateBack: () -> Unit,
) {
    composableWithPushTransitions(
        route = SHOW_QR_ROUTE,
    ) {
        ShowQrScreen(
            navigateBack = navigateBack,
        )
    }
}

fun NavController.navigateToShowQrScreen(navOptions: NavOptions? = null) {
    navigate(SHOW_QR_ROUTE, navOptions)
}

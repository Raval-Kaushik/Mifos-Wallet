package com.metagridrpt.savmoney.feature.make.transfer.success

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions

private const val TRANSFER_SUCCESS_ROUTE = "transfer_success_route"

fun NavGraphBuilder.transferSuccessScreen(
    navigateBack: () -> Unit,
) {
    composableWithSlideTransitions(route = TRANSFER_SUCCESS_ROUTE) {
        TransferSuccessScreen(
            navigateBack = navigateBack,
        )
    }
}

fun NavController.navigateTransferSuccess(
    navOptions: NavOptions? = null,
) {
    navigate(TRANSFER_SUCCESS_ROUTE, navOptions)
}

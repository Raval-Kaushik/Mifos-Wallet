package com.metagridrpt.savmoney.feature.make.transfer.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.make.transfer.MakeTransferScreen

private const val MAKE_TRANSFER_ROUTE_BASE = "make_transfer_route"
internal const val TRANSFER_ARG = "paymentData"

private const val TRANSFER_BASE_ROUTE = "$MAKE_TRANSFER_ROUTE_BASE/{$TRANSFER_ARG}"

fun NavGraphBuilder.transferScreen(
    navigateBack: () -> Unit,
    onTransferSuccess: () -> Unit,
) {
    composableWithPushTransitions(
        route = TRANSFER_BASE_ROUTE,
        arguments = listOf(
            navArgument(TRANSFER_ARG) {
                type = NavType.StringType
            },
        ),
    ) {
        MakeTransferScreen(
            navigateBack = navigateBack,
            onTransferSuccess = onTransferSuccess,
        )
    }
}

fun NavController.navigateToTransferScreen(
    paymentData: String,
    navOptions: NavOptions? = null,
) {
    navigate(
        route = "$MAKE_TRANSFER_ROUTE_BASE/$paymentData",
        navOptions = navOptions,
    )
}

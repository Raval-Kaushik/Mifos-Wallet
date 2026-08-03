package com.metagridrpt.savmoney.feature.history.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.history.detail.TransactionDetailScreen

const val TRANSACTION_DETAIL_ROUTE = "transaction_detail"
const val TRANSFER_ID = "transferId"

private const val BASE_ROUTE = "$TRANSACTION_DETAIL_ROUTE/$TRANSFER_ID={$TRANSFER_ID}"

fun NavGraphBuilder.transactionDetailNavigation(
    navigateBack: () -> Unit,
    navController: NavHostController,
) {
    composableWithSlideTransitions(
        route = BASE_ROUTE,
        arguments = listOf(
            navArgument(TRANSFER_ID) { type = NavType.LongType },
        ),
    ) {
        TransactionDetailScreen(
            onNavigateBack = navigateBack,
            navController = navController,
        )
    }
}

fun NavHostController.navigateToTransactionDetail(transferId: Long) {
    navigate("$TRANSACTION_DETAIL_ROUTE/$TRANSFER_ID=$transferId")
}

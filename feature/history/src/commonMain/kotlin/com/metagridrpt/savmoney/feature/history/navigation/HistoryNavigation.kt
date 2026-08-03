package com.metagridrpt.savmoney.feature.history.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.metagridrpt.savmoney.feature.history.HistoryScreen

const val HISTORY_ROUTE = "history_route"

fun NavGraphBuilder.historyNavigation(
    viewTransactionDetail: (Long) -> Unit,
) {
    composable(HISTORY_ROUTE) {
        HistoryScreen(
            viewTransferDetail = viewTransactionDetail,
        )
    }
}

fun NavController.navigateToHistory(navOptions: NavOptions? = null) {
    navigate(HISTORY_ROUTE, navOptions)
}

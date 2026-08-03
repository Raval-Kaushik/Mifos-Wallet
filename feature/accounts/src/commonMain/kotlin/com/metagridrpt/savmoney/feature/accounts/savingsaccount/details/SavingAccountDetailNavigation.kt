package com.metagridrpt.savmoney.feature.accounts.savingsaccount.details

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions

private const val ROUTE = "saving_account_detail"
private const val ACCOUNT_ID = "accountId"
private const val SHOW_ONLY_TRANSACTIONS = "showOnlyTransactions"

private const val BASE_ROUTE =
    "$ROUTE?$ACCOUNT_ID={$ACCOUNT_ID}&$SHOW_ONLY_TRANSACTIONS={$SHOW_ONLY_TRANSACTIONS}"

fun NavGraphBuilder.savingAccountDetailRoute(
    navigateBack: () -> Unit,
    onViewTransaction: (Long, Long) -> Unit,
) {
    composableWithSlideTransitions(
        route = BASE_ROUTE,
        arguments = listOf(
            navArgument(ACCOUNT_ID) { type = NavType.LongType },
            navArgument(SHOW_ONLY_TRANSACTIONS) {
                type = NavType.BoolType
                defaultValue = false
            },
        ),
    ) {
        SavingAccountDetailScreen(
            navigateBack = navigateBack,
            onViewTransaction = onViewTransaction,
        )
    }
}

fun NavController.navigateToSavingAccountDetails(
    accountId: Long,
    showOnlyTransactions: Boolean = false,
) {
    navigate("$ROUTE?$ACCOUNT_ID=$accountId&$SHOW_ONLY_TRANSACTIONS=$showOnlyTransactions")
}

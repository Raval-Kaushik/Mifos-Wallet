@file:Suppress("MaxLineLength")

package com.metagridrpt.savmoney.feature.history.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.history.transactions.SpecificTransactionsScreen

const val SPECIFIC_TRANSACTIONS_BASE_ROUTE = "specific_transactions_route"
const val ACCOUNT_ARG = "accountId"
const val TRANSACTIONS_ARG = "transactionId"

const val SPECIFIC_TRANSACTIONS_ROUTE = SPECIFIC_TRANSACTIONS_BASE_ROUTE +
    "&$ACCOUNT_ARG={$ACCOUNT_ARG}" +
    "&$TRANSACTIONS_ARG={$TRANSACTIONS_ARG}"

fun NavGraphBuilder.specificTransactionsScreen(
    navigateBack: () -> Unit,
    viewTransactionDetail: (Long) -> Unit,
) {
    composableWithSlideTransitions(
        route = SPECIFIC_TRANSACTIONS_ROUTE,
        arguments = listOf(
            navArgument(ACCOUNT_ARG) { type = NavType.LongType },
            navArgument(TRANSACTIONS_ARG) { type = NavType.LongType },
        ),
    ) {
        SpecificTransactionsScreen(
            navigateBack = navigateBack,
            viewTransaction = viewTransactionDetail,
        )
    }
}

fun NavController.navigateToSpecificTransaction(accountId: Long, transactionId: Long) {
    navigate(
        SPECIFIC_TRANSACTIONS_BASE_ROUTE +
            "&$ACCOUNT_ARG=$accountId&$TRANSACTIONS_ARG=$transactionId",
    )
}

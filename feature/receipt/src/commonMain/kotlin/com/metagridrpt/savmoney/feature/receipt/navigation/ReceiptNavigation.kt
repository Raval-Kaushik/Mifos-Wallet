package com.metagridrpt.savmoney.feature.receipt.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.receipt.ReceiptScreenRoute

const val RECEIPT_ROUTE = "receipt_route"

fun NavGraphBuilder.receiptScreen(
    onBackClick: () -> Unit,
) {
    composableWithSlideTransitions(
        route = "$RECEIPT_ROUTE/{transactionId}",
        arguments = listOf(
            navArgument("transactionId") { defaultValue = "" },
        ),
    ) {
        val transactionId = it.arguments?.getString("transactionId") ?: ""
        ReceiptScreenRoute(onBackClick = onBackClick, transactionId = transactionId)
    }
}

fun NavController.navigateToReceipt(transactionId: String = "", navOptions: NavOptions? = null) {
    this.navigate("$RECEIPT_ROUTE/$transactionId", navOptions)
}

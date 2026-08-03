package com.metagridrpt.savmoney.feature.invoices.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.invoices.details.InvoiceDetailScreen

const val INVOICE_ROUTE = "invoice_route"
const val INVOICE_DATA_ARG = "invoiceId"

fun NavController.navigateToInvoiceDetail(invoiceId: Long) {
    this.navigate("$INVOICE_ROUTE/$invoiceId")
}

fun NavGraphBuilder.invoiceDetailScreen(
    onNavigateBack: () -> Unit,
) {
    composableWithPushTransitions(
        route = "$INVOICE_ROUTE/{$INVOICE_DATA_ARG}",
        arguments = listOf(
            navArgument(INVOICE_DATA_ARG) { type = NavType.LongType },
        ),
    ) {
        InvoiceDetailScreen(
            navigateBack = onNavigateBack,
        )
    }
}

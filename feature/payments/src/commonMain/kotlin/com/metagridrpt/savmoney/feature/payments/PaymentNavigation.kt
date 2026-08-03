package com.metagridrpt.savmoney.feature.payments

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.metagridrpt.savmoney.core.ui.utility.TabContent

const val PAYMENTS_ROUTE = "payments_route"

fun NavController.navigateToPayments(navOptions: NavOptions) = navigate(PAYMENTS_ROUTE, navOptions)

fun NavGraphBuilder.paymentsScreen(
    tabContents: List<TabContent>,
) {
    composable(route = PAYMENTS_ROUTE) {
        PaymentsRoute(tabContents = tabContents)
    }
}

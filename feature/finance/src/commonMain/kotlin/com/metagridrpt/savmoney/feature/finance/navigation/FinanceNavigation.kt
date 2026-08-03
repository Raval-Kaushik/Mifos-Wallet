package com.metagridrpt.savmoney.feature.finance.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.metagridrpt.savmoney.core.ui.utility.TabContent
import com.metagridrpt.savmoney.feature.finance.FinanceRoute

const val FINANCE_ROUTE = "finance_route"

fun NavController.navigateToFinance(navOptions: NavOptions) = navigate(FINANCE_ROUTE, navOptions)

fun NavGraphBuilder.financeScreen(
    tabContents: List<TabContent>,
) {
    composable(route = FINANCE_ROUTE) {
        FinanceRoute(tabContents = tabContents)
    }
}

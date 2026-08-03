package com.metagridrpt.savmoney.feature.faq.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.faq.FaqScreenRoute

const val FAQ_ROUTE = "faq_route"

fun NavController.navigateToFAQ(navOptions: NavOptions? = null) {
    this.navigate(FAQ_ROUTE, navOptions)
}

fun NavGraphBuilder.faqScreen(
    navigateBack: () -> Unit,
) {
    composableWithSlideTransitions(route = FAQ_ROUTE) {
        FaqScreenRoute(
            navigateBack = navigateBack,
        )
    }
}

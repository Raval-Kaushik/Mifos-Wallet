package com.metagridrpt.savmoney.feature.kyc.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.kyc.KYCLevel3Screen

const val KYC_LEVEL_3_ROUTE = "kyc_level_3_route"

fun NavController.navigateToKYCLevel3(navOptions: NavOptions? = null) {
    this.navigate(KYC_LEVEL_3_ROUTE, navOptions)
}

fun NavGraphBuilder.kycLevel3Screen(
    navigateBack: () -> Unit,
) {
    composableWithPushTransitions(route = KYC_LEVEL_3_ROUTE) {
        KYCLevel3Screen(
            navigateBack = navigateBack,
        )
    }
}

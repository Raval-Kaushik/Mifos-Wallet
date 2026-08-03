package com.metagridrpt.savmoney.feature.kyc.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.kyc.KYCLevel2Screen

const val KYC_LEVEL_2_ROUTE = "kyc_level_2_route"

fun NavController.navigateToKYCLevel2(navOptions: NavOptions? = null) {
    this.navigate(KYC_LEVEL_2_ROUTE, navOptions)
}

fun NavGraphBuilder.kycLevel2Screen(
    navigateBack: () -> Unit,
    navigateToLevel3: () -> Unit,
) {
    composableWithPushTransitions(route = KYC_LEVEL_2_ROUTE) {
        KYCLevel2Screen(
            navigateBack = navigateBack,
            navigateToLevel3 = navigateToLevel3,
        )
    }
}

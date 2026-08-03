package com.metagridrpt.savmoney.feature.kyc.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.kyc.KYCLevel1Screen

const val KYC_LEVEL_1_ROUTE = "kyc_level_1_route"

fun NavController.navigateToKYCLevel1() {
    this.navigate(KYC_LEVEL_1_ROUTE)
}

fun NavGraphBuilder.kycLevel1Screen(
    navigateBack: () -> Unit,
    navigateToKycLevel2: () -> Unit,
) {
    composableWithPushTransitions(route = KYC_LEVEL_1_ROUTE) {
        KYCLevel1Screen(
            navigateBack = navigateBack,
            navigateToKycLevel2 = navigateToKycLevel2,
        )
    }
}

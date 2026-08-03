@file:Suppress("MaxLineLength")

package com.metagridrpt.savmoney.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.auth.mobileVerify.MobileVerificationScreen

const val MOBILE_VERIFICATION_ROUTE = "mobile_verification_route"

fun NavGraphBuilder.mobileVerificationScreen(
    onNavigateBack: () -> Unit,
    onOtpVerificationSuccess: (String) -> Unit,
) {
    composableWithSlideTransitions(
        route = MOBILE_VERIFICATION_ROUTE,
    ) {
        MobileVerificationScreen(
            onNavigateBack = onNavigateBack,
            onOtpVerificationSuccess = onOtpVerificationSuccess,
        )
    }
}

fun NavController.navigateToMobileVerification() {
    this.navigate(MOBILE_VERIFICATION_ROUTE)
}

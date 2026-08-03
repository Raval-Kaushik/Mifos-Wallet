@file:Suppress("MaxLineLength")

package com.metagridrpt.savmoney.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.auth.signup.SignupScreen

const val SIGNUP_ROUTE = "signup_route"

fun NavGraphBuilder.signupScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: (String) -> Unit,
) {
    composableWithPushTransitions(
        route = "$SIGNUP_ROUTE?savingsProductId={savingsProductId}" +
            "&mobileNumber={mobileNumber}&businessName={businessName}",
        arguments = listOf(
            navArgument("savingsProductId") {
                type = NavType.IntType
                defaultValue = 0
            },
            navArgument("mobileNumber") {
                type = NavType.StringType
                defaultValue = ""
            },
            navArgument("businessName") {
                type = NavType.StringType
                defaultValue = ""
            },
        ),
    ) {
        SignupScreen(
            onNavigateBack = onNavigateBack,
            onNavigateToLogin = onNavigateToLogin,
        )
    }
}

fun NavController.navigateToSignup(
    savingsProductId: Int = 0,
    mobileNumber: String = "",
    businessName: String = "",
) {
    this.navigate(
        "$SIGNUP_ROUTE?savingsProductId=$savingsProductId" +
            "&mobileNumber=$mobileNumber&businessName=$businessName",
    )
}

package com.metagridrpt.savmoney.feature.auth.socialSignup

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val SIGNUP_METHOD_ROUTE = "signup_method_route"

fun NavGraphBuilder.signupMethodScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSignUp: (savingsProductId: Int) -> Unit,
) {
    composable(
        route = SIGNUP_METHOD_ROUTE,
    ) {
        SignupMethodScreen(
            onDismissSignUp = onNavigateBack,
            navigateToSignupScreen = onNavigateToSignUp,
        )
    }
}

fun NavController.navigateToSignupMethod() {
    this.navigate(SIGNUP_METHOD_ROUTE)
}

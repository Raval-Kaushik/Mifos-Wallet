package com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.feature.auth.forgotpassword.ForgotPasswordOtpScreen
import com.metagridrpt.savmoney.feature.auth.forgotpassword.ForgotPasswordScreen
import com.metagridrpt.savmoney.feature.auth.forgotpassword.ResetPasswordScreen

const val FORGOT_PASSWORD_ROUTE = "forgot_password_route"
const val FORGOT_PASSWORD_OTP_ROUTE = "forgot_password_otp_route"
const val RESET_PASSWORD_ROUTE = "reset_password_route"

fun NavGraphBuilder.forgotPasswordScreen(
    onNavigateBack: () -> Unit,
    navigateToOtpVerification: (String) -> Unit,
) {
    composable(route = FORGOT_PASSWORD_ROUTE) {
        ForgotPasswordScreen(
            onNavigateBack = onNavigateBack,
            navigateToOtpVerification = navigateToOtpVerification,
        )
    }
}

fun NavGraphBuilder.forgotPasswordOtpScreen(
    onNavigateBack: () -> Unit,
    navigateToResetPassword: (String) -> Unit,
) {
    composable(
        route = "$FORGOT_PASSWORD_OTP_ROUTE/{email}",
        arguments = listOf(
            navArgument("email") {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        val email = backStackEntry.arguments?.getString("email") ?: ""
        ForgotPasswordOtpScreen(
            onNavigateBack = onNavigateBack,
            navigateToResetPassword = navigateToResetPassword,
            email = email,
        )
    }
}

fun NavGraphBuilder.resetPasswordScreen(
    onNavigateBack: () -> Unit,
    navigateToLogin: (String) -> Unit,
) {
    composable(
        route = "$RESET_PASSWORD_ROUTE/{email}",
        arguments = listOf(
            navArgument("email") {
                type = NavType.StringType
            },
        ),
    ) { backStackEntry ->
        val email = backStackEntry.arguments?.getString("email") ?: ""
        ResetPasswordScreen(
            onNavigateBack = onNavigateBack,
            navigateToLogin = navigateToLogin,
            email = email,
        )
    }
}

fun NavController.navigateToForgotPassword() {
    this.navigate(FORGOT_PASSWORD_ROUTE)
}

fun NavController.navigateToForgotPasswordOtp(email: String) {
    this.navigate("$FORGOT_PASSWORD_OTP_ROUTE/$email")
}

fun NavController.navigateToResetPassword(email: String) {
    this.navigate("$RESET_PASSWORD_ROUTE/$email")
}

package com.metagridrpt.savmoney.shared.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.forgotPasswordOtpScreen
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.forgotPasswordScreen
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.navigateToForgotPassword
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.navigateToForgotPasswordOtp
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.navigateToResetPassword
import com.metagridrpt.savmoney.feature.auth.forgotpassword.navigation.resetPasswordScreen
import com.metagridrpt.savmoney.feature.auth.navigation.LOGIN_ROUTE
import com.metagridrpt.savmoney.feature.auth.navigation.loginScreen
import com.metagridrpt.savmoney.feature.auth.navigation.mobileVerificationScreen
import com.metagridrpt.savmoney.feature.auth.navigation.navigateToLogin
import com.metagridrpt.savmoney.feature.auth.navigation.navigateToSignup
import com.metagridrpt.savmoney.feature.auth.navigation.signupScreen
import com.metagridrpt.savmoney.feature.auth.socialSignup.navigateToSignupMethod
import com.metagridrpt.savmoney.feature.auth.socialSignup.signupMethodScreen
import com.metagridrpt.savmoney.library.passcode.navigateToPasscodeScreen

internal fun NavGraphBuilder.loginNavGraph(
    navController: NavController,
    onRegisterDevice: (clientId: String) -> Unit,
) {
    navigation(
        route = MifosNavGraph.LOGIN_GRAPH,
        startDestination = LOGIN_ROUTE,
    ) {
        loginScreen(
            onNavigateBack = navController::popBackStack,
            onNavigateToPasscodeScreen = {
                navController.navigateToPasscodeScreen(
                    options = NavOptions.Builder()
                        .setPopUpTo(MifosNavGraph.LOGIN_GRAPH, true)
                        .build(),
                )
            },
            onNavigateToSignupScreen = navController::navigateToSignupMethod,
            onNavigateToForgotPassword = navController::navigateToForgotPassword,
            onRegisterDevice = onRegisterDevice,
            onUpdateDeviceId = { deviceId ->
                // Update device ID for session management
                // This will be handled by the SessionManager when we get to MainActivity
            },
        )

        forgotPasswordScreen(
            onNavigateBack = navController::popBackStack,
            navigateToOtpVerification = { email ->
                navController.navigateToForgotPasswordOtp(email = email)
            },
        )

        forgotPasswordOtpScreen(
            onNavigateBack = navController::popBackStack,
            navigateToResetPassword = { email ->
                navController.navigateToResetPassword(email = email)
            },
        )

        resetPasswordScreen(
            onNavigateBack = navController::popBackStack,
            navigateToLogin = { _ ->
                navController.navigateToLogin()
            },
        )

        signupMethodScreen(
            onNavigateBack = navController::popBackStack,
            onNavigateToSignUp = {
                navController.navigateToSignup(savingsProductId = it)
            },
        )

        signupScreen(
            onNavigateBack = navController::popBackStack,
            onNavigateToLogin = navController::navigateToLogin,
        )

        mobileVerificationScreen(
            onNavigateBack = navController::popBackStack,
            onOtpVerificationSuccess = { fullNumber ->
                navController.navigateToSignup(mobileNumber = fullNumber)
            },
        )
    }
}

package com.metagridrpt.savmoney.feature.kyc.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.feature.kyc.KYCScreen

const val KYC_ROUTE = "kyc_route"
const val FROM_HOME_ARG = "from_home"

fun NavController.navigateToKYC(fromHome: Boolean = false) {
    val route = if (fromHome) "$KYC_ROUTE?$FROM_HOME_ARG=true" else KYC_ROUTE
    this.navigate(route)
}

fun NavGraphBuilder.kycScreen(
    onLevel1Clicked: () -> Unit,
    onLevel2Clicked: () -> Unit,
    onLevel3Clicked: () -> Unit,
    onBackClick: () -> Unit = {},
) {
    composable(
        route = "$KYC_ROUTE?$FROM_HOME_ARG={$FROM_HOME_ARG}",
        arguments = listOf(
            navArgument(FROM_HOME_ARG) {
                defaultValue = false
                nullable = false
                type = NavType.BoolType
            },
        ),
    ) { backStackEntry ->
        val fromHome = backStackEntry.arguments?.getBoolean(FROM_HOME_ARG) ?: false
        KYCScreen(
            onLevel1Clicked = onLevel1Clicked,
            onLevel2Clicked = onLevel2Clicked,
            onLevel3Clicked = onLevel3Clicked,
            showBackButton = fromHome,
            onBackClick = onBackClick,
        )
    }
}

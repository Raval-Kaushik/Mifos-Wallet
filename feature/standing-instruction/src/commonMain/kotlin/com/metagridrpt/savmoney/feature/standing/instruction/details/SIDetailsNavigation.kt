package com.metagridrpt.savmoney.feature.standing.instruction.details

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions

private const val SID_DETAILS_ROUTE = "sid_details_route"
private const val SID_DETAILS_ARG = "instructionId"

private const val BASE_ROUTE = "$SID_DETAILS_ROUTE/{$SID_DETAILS_ARG}"

fun NavGraphBuilder.siDetailsScreen(
    navigateBack: () -> Unit,
) {
    composableWithPushTransitions(
        route = BASE_ROUTE,
        arguments = listOf(navArgument(SID_DETAILS_ARG) { type = NavType.LongType }),
    ) {
        SIDetailsScreen(
            navigateBack = navigateBack,
        )
    }
}

fun NavController.navigateSIDetails(instructionId: Long, navOptions: NavOptions? = null) {
    navigate(route = "$SID_DETAILS_ROUTE/$instructionId", navOptions)
}

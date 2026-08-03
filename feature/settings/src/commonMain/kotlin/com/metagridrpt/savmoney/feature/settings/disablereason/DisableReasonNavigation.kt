package com.metagridrpt.savmoney.feature.settings.disablereason

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions

const val DISABLE_REASON_ROUTE = "disable_reason_route"
const val ACCOUNT_ID_ARG = "accountId"
const val CODE_ID_ARG = "codeId"

fun NavController.navigateToDisableReason(
    accountId: Long,
    codeId: Long,
    navOptions: NavOptions? = null,
) {
    this.navigate("$DISABLE_REASON_ROUTE/$accountId/$codeId", navOptions)
}

fun NavGraphBuilder.disableReasonScreen(
    navigateBack: () -> Unit,
    onDisableSuccess: () -> Unit,
) {
    composableWithSlideTransitions(
        route = "$DISABLE_REASON_ROUTE/{$ACCOUNT_ID_ARG}/{$CODE_ID_ARG}",
        arguments = listOf(
            navArgument(ACCOUNT_ID_ARG) { type = NavType.LongType },
            navArgument(CODE_ID_ARG) { type = NavType.LongType },
        ),
    ) {
        DisableReasonScreen(
            navigateBack = navigateBack,
            onDisableSuccess = onDisableSuccess,
        )
    }
}

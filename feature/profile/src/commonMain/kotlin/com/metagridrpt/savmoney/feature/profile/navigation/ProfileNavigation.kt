package com.metagridrpt.savmoney.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.navigation
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.profile.ProfileScreen

private const val PROFILE_NAVIGATION = "profile_navigation"
const val PROFILE_ROUTE = "profile_route"

fun NavController.navigateToProfile(navOptions: NavOptions) =
    navigate(PROFILE_NAVIGATION, navOptions)

internal fun NavGraphBuilder.profileScreen(
    onEditProfile: () -> Unit,
    onLinkBankAccount: () -> Unit,
    showQrCode: () -> Unit,
) {
    composableWithPushTransitions(route = PROFILE_ROUTE) {
        ProfileScreen(
            onEditProfile = onEditProfile,
            onLinkBackAccount = onLinkBankAccount,
            showQrCode = showQrCode,
        )
    }
}

fun NavGraphBuilder.profileNavGraph(
    navController: NavController,
    onLinkBankAccount: () -> Unit,
    showQrCode: () -> Unit,
) {
    navigation(
        route = PROFILE_NAVIGATION,
        startDestination = PROFILE_ROUTE,
    ) {
        profileScreen(
            onEditProfile = navController::navigateToEditProfile,
            onLinkBankAccount = onLinkBankAccount,
            showQrCode = showQrCode,
        )

        editProfileScreen(
            onBackPress = navController::navigateUp,
        )
    }
}

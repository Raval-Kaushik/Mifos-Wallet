package com.metagridrpt.savmoney.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import com.metagridrpt.savmoney.core.ui.composableWithPushTransitions
import com.metagridrpt.savmoney.feature.profile.edit.EditProfileScreen

const val EDIT_PROFILE_ROUTE = "edit_profile_route"
fun NavController.navigateToEditProfile(navOptions: NavOptions? = null) =
    navigate(EDIT_PROFILE_ROUTE, navOptions)

internal fun NavGraphBuilder.editProfileScreen(
    onBackPress: () -> Unit,
) {
    composableWithPushTransitions(route = EDIT_PROFILE_ROUTE) {
        EditProfileScreen(
            onBackClick = onBackPress,
        )
    }
}

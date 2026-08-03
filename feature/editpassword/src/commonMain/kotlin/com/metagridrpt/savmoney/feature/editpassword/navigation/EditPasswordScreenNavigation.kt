package com.metagridrpt.savmoney.feature.editpassword.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.metagridrpt.savmoney.core.ui.composableWithSlideTransitions
import com.metagridrpt.savmoney.feature.editpassword.EditPasswordScreen

const val EDIT_PASSWORD_ROUTE = "edit_password_route"

fun NavGraphBuilder.editPasswordScreen(
    navigateBack: () -> Unit,
    onLogOut: () -> Unit,
) {
    composableWithSlideTransitions(route = EDIT_PASSWORD_ROUTE) {
        EditPasswordScreen(
            navigateBack = navigateBack,
            onLogout = onLogOut,
        )
    }
}

fun NavController.navigateToEditPassword() {
    this.navigate(EDIT_PASSWORD_ROUTE)
}

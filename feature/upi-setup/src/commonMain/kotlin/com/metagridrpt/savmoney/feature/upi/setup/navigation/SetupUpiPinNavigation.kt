package com.metagridrpt.savmoney.feature.upi.setup.navigation

import androidx.core.bundle.Bundle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.metagridrpt.savmoney.core.common.Constants
import com.metagridrpt.savmoney.core.model.bank.BankAccountDetails
import com.metagridrpt.savmoney.feature.upi.setup.screens.SetupUpiPinScreenRoute

const val SETUP_UPI_PIN_ROUTE = "setup_upi_pin_route"

fun NavGraphBuilder.setupUpiPinScreen(
    navigateBack: () -> Unit,
) {
    composable(
        route = "$SETUP_UPI_PIN_ROUTE/{${Constants.INDEX}}/{${Constants.TYPE}}",
        arguments = listOf(
            navArgument(Constants.INDEX) { type = NavType.IntType },
            navArgument(Constants.TYPE) { type = NavType.StringType },
        ),
    ) { backStackEntry ->
        val bankAccountDetails = BankAccountDetails(
            accountNo = "sanctus",
            bankName = null,
            accountHolderName = null,
            branch = null,
            ifsc = null,
            type = null,
            isUpiEnabled = false,
            upiPin = null,
        )
        val index = backStackEntry.arguments?.getInt(Constants.INDEX) ?: 0
        val type = backStackEntry.arguments?.getString(Constants.TYPE) ?: ""

        SetupUpiPinScreenRoute(
            type = type,
            index = index,
            bankAccountDetails = bankAccountDetails,
            onBackPress = navigateBack,
        )
    }
}

fun NavController.navigateToSetupUpiPin(
    bankAccountDetails: BankAccountDetails,
    index: Int,
    type: String,
) {
    val bundle = Bundle().apply {
        putString(Constants.BANK_ACCOUNT_DETAILS, bankAccountDetails.toString())
    }
    this.navigate("$SETUP_UPI_PIN_ROUTE/$index/$type") {
        this.launchSingleTop = true
        this.restoreState = true
    }
    currentBackStackEntry?.arguments?.putAll(bundle)
}

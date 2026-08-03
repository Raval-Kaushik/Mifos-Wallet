package com.metagridrpt.savmoney.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.metagridrpt.savmoney.core.ui.utility.TabContent
import com.metagridrpt.savmoney.feature.accounts.AccountsScreen
import com.metagridrpt.savmoney.feature.accounts.beneficiary.addEditBeneficiaryScreen
import com.metagridrpt.savmoney.feature.accounts.beneficiary.navigateToBeneficiaryAddEdit
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.SavingsAddEditType
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.addEditSavingAccountScreen
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.details.navigateToSavingAccountDetails
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.details.savingAccountDetailRoute
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.navigateToSavingAccountAddEdit
import com.metagridrpt.savmoney.feature.editpassword.navigation.editPasswordScreen
import com.metagridrpt.savmoney.feature.editpassword.navigation.navigateToEditPassword
import com.metagridrpt.savmoney.feature.faq.navigation.faqScreen
import com.metagridrpt.savmoney.feature.faq.navigation.navigateToFAQ
import com.metagridrpt.savmoney.feature.finance.FinanceScreenContents
import com.metagridrpt.savmoney.feature.finance.navigation.FINANCE_ROUTE
import com.metagridrpt.savmoney.feature.finance.navigation.financeScreen
import com.metagridrpt.savmoney.feature.history.HistoryScreen
import com.metagridrpt.savmoney.feature.history.navigation.historyNavigation
import com.metagridrpt.savmoney.feature.history.navigation.navigateToSpecificTransaction
import com.metagridrpt.savmoney.feature.history.navigation.navigateToTransactionDetail
import com.metagridrpt.savmoney.feature.history.navigation.specificTransactionsScreen
import com.metagridrpt.savmoney.feature.history.navigation.transactionDetailNavigation
import com.metagridrpt.savmoney.feature.home.navigation.HOME_ROUTE
import com.metagridrpt.savmoney.feature.home.navigation.homeScreen
import com.metagridrpt.savmoney.feature.invoices.InvoiceScreen
import com.metagridrpt.savmoney.feature.invoices.navigation.invoiceDetailScreen
import com.metagridrpt.savmoney.feature.invoices.navigation.navigateToInvoiceDetail
import com.metagridrpt.savmoney.feature.kyc.KYCScreen
import com.metagridrpt.savmoney.feature.kyc.navigation.kycLevel1Screen
import com.metagridrpt.savmoney.feature.kyc.navigation.kycLevel2Screen
import com.metagridrpt.savmoney.feature.kyc.navigation.kycLevel3Screen
import com.metagridrpt.savmoney.feature.kyc.navigation.kycScreen
import com.metagridrpt.savmoney.feature.kyc.navigation.navigateToKYC
import com.metagridrpt.savmoney.feature.kyc.navigation.navigateToKYCLevel1
import com.metagridrpt.savmoney.feature.kyc.navigation.navigateToKYCLevel2
import com.metagridrpt.savmoney.feature.kyc.navigation.navigateToKYCLevel3
import com.metagridrpt.savmoney.feature.make.transfer.navigation.navigateToTransferScreen
import com.metagridrpt.savmoney.feature.make.transfer.navigation.transferScreen
import com.metagridrpt.savmoney.feature.make.transfer.success.navigateTransferSuccess
import com.metagridrpt.savmoney.feature.make.transfer.success.transferSuccessScreen
import com.metagridrpt.savmoney.feature.merchants.navigation.merchantTransferScreen
import com.metagridrpt.savmoney.feature.merchants.navigation.navigateToMerchantTransferScreen
import com.metagridrpt.savmoney.feature.merchants.ui.MerchantScreen
import com.metagridrpt.savmoney.feature.notification.navigateToNotificationSettings
import com.metagridrpt.savmoney.feature.notification.notificationScreen
import com.metagridrpt.savmoney.feature.notification.notificationSettingsScreen
import com.metagridrpt.savmoney.feature.payments.PaymentsScreenContents
import com.metagridrpt.savmoney.feature.payments.RequestScreen
import com.metagridrpt.savmoney.feature.payments.paymentsScreen
import com.metagridrpt.savmoney.feature.profile.navigation.profileNavGraph
import com.metagridrpt.savmoney.feature.qr.navigation.SCAN_QR_ROUTE
import com.metagridrpt.savmoney.feature.qr.navigation.navigateToScanQr
import com.metagridrpt.savmoney.feature.qr.navigation.scanQrScreen
import com.metagridrpt.savmoney.feature.receipt.navigation.receiptScreen
import com.metagridrpt.savmoney.feature.request.money.navigation.navigateToShowQrScreen
import com.metagridrpt.savmoney.feature.request.money.navigation.showQrScreen
import com.metagridrpt.savmoney.feature.savedcards.CardsScreen
import com.metagridrpt.savmoney.feature.savedcards.createOrUpdate.addEditCardScreen
import com.metagridrpt.savmoney.feature.savedcards.createOrUpdate.navigateToCardAddEdit
import com.metagridrpt.savmoney.feature.savedcards.details.cardDetailRoute
import com.metagridrpt.savmoney.feature.savedcards.details.navigateToCardDetails
import com.metagridrpt.savmoney.feature.send.money.SendMoneyScreen
import com.metagridrpt.savmoney.feature.send.money.navigation.SEND_MONEY_BASE_ROUTE
import com.metagridrpt.savmoney.feature.send.money.navigation.navigateToSendMoneyScreen
import com.metagridrpt.savmoney.feature.send.money.navigation.sendMoneyScreen
import com.metagridrpt.savmoney.feature.settings.disablereason.disableReasonScreen
import com.metagridrpt.savmoney.feature.settings.disablereason.navigateToDisableReason
import com.metagridrpt.savmoney.feature.settings.navigation.settingsScreen
import com.metagridrpt.savmoney.feature.standing.instruction.StandingInstructionsScreen
import com.metagridrpt.savmoney.feature.standing.instruction.createOrUpdate.addEditSIScreen
import com.metagridrpt.savmoney.feature.standing.instruction.createOrUpdate.navigateToSIAddEdit
import com.metagridrpt.savmoney.feature.standing.instruction.details.navigateSIDetails
import com.metagridrpt.savmoney.feature.standing.instruction.details.siDetailsScreen
import com.metagridrpt.savmoney.feature.upi.setup.navigation.setupUpiPinScreen
import com.metagridrpt.savmoney.library.passcode.MODE_CHANGE
import com.metagridrpt.savmoney.library.passcode.MODE_PARAM
import com.metagridrpt.savmoney.library.passcode.PASSCODE_SCREEN
import com.metagridrpt.savmoney.library.passcode.passcodeRoute
import com.metagridrpt.savmoney.shared.ui.MifosAppState

@Composable
internal fun MifosNavHost(
    appState: MifosAppState,
    onClickLogout: () -> Unit,
    modifier: Modifier = Modifier,
    isBiometricAvailable: Boolean = false,
    onBiometricAuthRequest: (() -> Unit)? = null,
) {
    val navController = appState.navController

    val paymentsTabContents = listOf(
        TabContent(PaymentsScreenContents.SEND.name) {
            SendMoneyScreen(
                onBackClick = navController::navigateUp,
                navigateToTransferScreen = navController::navigateToTransferScreen,
                navigateToScanQrScreen = navController::navigateToScanQr,
                showTopBar = false,
            )
        },
        TabContent(PaymentsScreenContents.REQUEST.name) {
            RequestScreen(
                showQr = navController::navigateToShowQrScreen,
            )
        },
        TabContent(PaymentsScreenContents.HISTORY.name) {
            HistoryScreen(
                viewTransferDetail = navController::navigateToTransactionDetail,
            )
        },
        TabContent(PaymentsScreenContents.SI.name) {
            StandingInstructionsScreen(
                onAddEditSI = navController::navigateToSIAddEdit,
                onShowSIDetails = navController::navigateSIDetails,
            )
        },
        TabContent(PaymentsScreenContents.INVOICES.name) {
            InvoiceScreen(
                navigateToInvoiceDetailScreen = navController::navigateToInvoiceDetail,
            )
        },
    )

    val tabContents = listOf(
        TabContent(FinanceScreenContents.ACCOUNTS.name) {
            AccountsScreen(
                onAddEditSavingsAccount = navController::navigateToSavingAccountAddEdit,
                onViewSavingAccountDetails = navController::navigateToSavingAccountDetails,
                onAddOrEditBeneficiary = navController::navigateToBeneficiaryAddEdit,
            )
        },
        TabContent(FinanceScreenContents.CARDS.name) {
            CardsScreen(
                navigateToViewDetail = navController::navigateToCardDetails,
                navigateToAddEdit = navController::navigateToCardAddEdit,
            )
        },
        TabContent(FinanceScreenContents.MERCHANTS.name) {
            MerchantScreen(
                navigateToMerchantTransfer = { vpa, name, accountNumber ->
                    navController.navigateToMerchantTransferScreen(
                        merchantVPA = vpa,
                        merchantName = name,
                        merchantAccountNumber = accountNumber,
                    )
                },
            )
        },
        TabContent(FinanceScreenContents.KYC.name) {
            KYCScreen(
                onLevel1Clicked = navController::navigateToKYCLevel1,
                onLevel2Clicked = navController::navigateToKYCLevel2,
                onLevel3Clicked = navController::navigateToKYCLevel3,
            )
        },
    )

    NavHost(
        route = MifosNavGraph.MAIN_GRAPH,
        startDestination = HOME_ROUTE,
        navController = navController,
        modifier = modifier,
    ) {
        homeScreen(
            onNavigateBack = navController::popBackStack,
            onRequest = {
                navController.navigateToShowQrScreen()
            },
            onPay = navController::navigateToSendMoneyScreen,
            navigateToTransactionDetail = navController::navigateToSpecificTransaction,
            navigateToAccountDetail = { accountId, showOnlyTransactions ->
                navController.navigateToSavingAccountDetails(accountId, showOnlyTransactions)
            },
            navigateToKYC = { navController.navigateToKYC(fromHome = true) },
        )

        settingsScreen(
            onBackPress = navController::navigateUp,
            onLogout = onClickLogout,
            onChangePasscode = {
                // Navigate to the change passcode screen
                navController.navigate(
                    route = "$PASSCODE_SCREEN?$MODE_PARAM=$MODE_CHANGE",
                    navOptions {
                        launchSingleTop = true
                    },
                )
            },
            navigateToEditPasswordScreen = navController::navigateToEditPassword,
            navigateToFaqScreen = navController::navigateToFAQ,
            navigateToNotificationSettings = navController::navigateToNotificationSettings,
            navigateToDisableReasonScreen = { clientId, codeId ->
                navController.navigateToDisableReason(clientId, codeId)
            },
        )

        faqScreen(
            navigateBack = navController::navigateUp,
        )

        editPasswordScreen(
            navigateBack = navController::navigateUp,
            onLogOut = onClickLogout,
        )

        profileNavGraph(
            navController = navController,
            onLinkBankAccount = {
                navController.navigateToSavingAccountAddEdit(SavingsAddEditType.AddItem)
            },
            showQrCode = navController::navigateToShowQrScreen,
        )

        historyNavigation(
            viewTransactionDetail = navController::navigateToTransactionDetail,
        )

        paymentsScreen(tabContents = paymentsTabContents)

        financeScreen(tabContents = tabContents)

        specificTransactionsScreen(
            navigateBack = navController::navigateUp,
            viewTransactionDetail = navController::navigateToTransactionDetail,
        )

        transactionDetailNavigation(
            navController = navController,
            navigateBack = navController::navigateUp,
        )

        addEditBeneficiaryScreen(
            navigateBack = navController::navigateUp,
        )

        savingAccountDetailRoute(
            navigateBack = navController::navigateUp,
            onViewTransaction = navController::navigateToSpecificTransaction,
        )

        addEditSavingAccountScreen(
            navigateBack = navController::navigateUp,
        )

        invoiceDetailScreen(
            onNavigateBack = navController::navigateUp,
        )

        kycScreen(
            onLevel1Clicked = navController::navigateToKYCLevel1,
            onLevel2Clicked = navController::navigateToKYCLevel2,
            onLevel3Clicked = navController::navigateToKYCLevel3,
            onBackClick = navController::navigateUp,
        )

        kycLevel1Screen(
            navigateBack = navController::navigateUp,
            navigateToKycLevel2 = {
                navController.navigateToKYCLevel2(
                    navOptions {
                        restoreState = true
                        popUpTo(FINANCE_ROUTE)
                    },
                )
            },
        )

        kycLevel2Screen(
            navigateBack = navController::navigateUp,
            navigateToLevel3 = {
                navController.navigateToKYCLevel3(
                    navOptions {
                        restoreState = true
                        popUpTo(FINANCE_ROUTE)
                    },
                )
            },
        )

        kycLevel3Screen(
            navigateBack = navController::navigateUp,
        )

        notificationScreen(
            navigateBack = navController::navigateUp,
        )

        notificationSettingsScreen(
            navigateBack = navController::navigateUp,
        )

        cardDetailRoute(
            navigateBack = navController::navigateUp,
        )

        addEditCardScreen(
            navigateBack = navController::navigateUp,
        )

        receiptScreen(
            onBackClick = navController::navigateUp,
        )

        addEditSIScreen(
            navigateBack = navController::navigateUp,
        )

        siDetailsScreen(navigateBack = navController::navigateUp)

        showQrScreen(
            navigateBack = navController::navigateUp,
        )

        sendMoneyScreen(
            onBackClick = navController::popBackStack,
            navigateToTransferScreen = navController::navigateToTransferScreen,
            navigateToScanQrScreen = navController::navigateToScanQr,
        )

        transferScreen(
            navigateBack = navController::popBackStack,
            onTransferSuccess = {
                navController.navigateTransferSuccess(
                    navOptions {
                        popUpTo(SEND_MONEY_BASE_ROUTE) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    },
                )
            },
        )

        transferSuccessScreen(
            navigateBack = {
                navController.navigate(HOME_ROUTE) {
                    popUpTo(HOME_ROUTE) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            },
        )

        scanQrScreen(
            navigateBack = navController::popBackStack,
            navigateToSendScreen = {
                navController.navigateToSendMoneyScreen(
                    requestData = it,
                    navOptions = navOptions {
                        popUpTo(SCAN_QR_ROUTE) {
                            inclusive = true
                        }
                    },
                )
            },
        )

        merchantTransferScreen(
            proceedWithMakeTransferFlow = { _, _ -> },
            onBackPressed = navController::navigateUp,
        )

        setupUpiPinScreen(
            navigateBack = navController::navigateUp,
        )

        disableReasonScreen(
            navigateBack = navController::navigateUp,
            onDisableSuccess = onClickLogout,
        )

        passcodeRoute(
            onForgotButton = { navController.navigateUp() },
            onSkipButton = { navController.navigateUp() },
            onPasscodeConfirm = {
                navController.popBackStack()
            },
            onPasscodeRejected = { /* Do nothing, handled in the screen */ },
            isBiometricAvailable = isBiometricAvailable,
            onBiometricAuthRequest = onBiometricAuthRequest,
        )
    }
}

package com.metagridrpt.savmoney.core.network

class FineractApiManager(
    private val ktorfitClient: com.metagridrpt.savmoney.core.network.KtorfitClient,
) {

    val authenticationApi by lazy { ktorfitClient.authenticationApi }

    val clientsApi by lazy { ktorfitClient.clientsApi }

    val registrationAPi by lazy { ktorfitClient.registrationAPi }

    val searchApi by lazy { ktorfitClient.searchApi }

    val documentApi by lazy { ktorfitClient.documentApi }

    val runReportApi by lazy { ktorfitClient.runReportApi }

    val twoFactorAuthApi by lazy { ktorfitClient.twoFactorAuthApi }

    val accountTransfersApi by lazy { ktorfitClient.accountTransfersApi }

    val savedCardApi by lazy { ktorfitClient.savedCardApi }

    val kycLevel1Api by lazy { ktorfitClient.kycLevel1Api }

    val invoiceApi by lazy { ktorfitClient.invoiceApi }

    val userApi by lazy { ktorfitClient.userApi }

    val thirdPartyTransferApi by lazy { ktorfitClient.thirdPartyTransferApi }

    // val notificationApi by lazy { ktorfitClient.notificationApi }

    val savingsAccountsApi by lazy { ktorfitClient.savingsAccountsApi }

    val standingInstructionApi by lazy { ktorfitClient.standingInstructionApi }
}

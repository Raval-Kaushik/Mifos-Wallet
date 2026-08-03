package com.metagridrpt.savmoney.core.network

class SelfServiceApiManager(
    private val ktorfitClient: com.metagridrpt.savmoney.core.network.KtorfitClient,
) {
    val authenticationApi by lazy { ktorfitClient.authenticationApi }

    val clientsApi by lazy { ktorfitClient.clientsApi }

    val savingAccountsListApi by lazy { ktorfitClient.savingsAccountsApi }

    val registrationAPi by lazy { ktorfitClient.registrationAPi }

    val beneficiaryApi by lazy { ktorfitClient.beneficiaryApi }

    val thirdPartyTransferApi by lazy { ktorfitClient.thirdPartyTransferApi }

    val notificationApi by lazy { ktorfitClient.notificationApi }
}

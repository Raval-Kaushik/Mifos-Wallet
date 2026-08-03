package com.metagridrpt.savmoney.core.network

import com.metagridrpt.savmoney.core.network.services.createAccountTransfersService
import com.metagridrpt.savmoney.core.network.services.createAuthenticationService
import com.metagridrpt.savmoney.core.network.services.createBeneficiaryService
import com.metagridrpt.savmoney.core.network.services.createClientService
import com.metagridrpt.savmoney.core.network.services.createDocumentService
import com.metagridrpt.savmoney.core.network.services.createInvoiceService
import com.metagridrpt.savmoney.core.network.services.createKYCLevel1Service
import com.metagridrpt.savmoney.core.network.services.createNotificationService
import com.metagridrpt.savmoney.core.network.services.createRegistrationService
import com.metagridrpt.savmoney.core.network.services.createRunReportService
import com.metagridrpt.savmoney.core.network.services.createSavedCardService
import com.metagridrpt.savmoney.core.network.services.createSavingsAccountsService
import com.metagridrpt.savmoney.core.network.services.createSearchService
import com.metagridrpt.savmoney.core.network.services.createStandingInstructionService
import com.metagridrpt.savmoney.core.network.services.createThirdPartyTransferService
import com.metagridrpt.savmoney.core.network.services.createTwoFactorAuthService
import com.metagridrpt.savmoney.core.network.services.createUserService
import com.metagridrpt.savmoney.core.network.utils.FlowConverterFactory
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient

class KtorfitClient(
    ktorfit: Ktorfit,
) {
    internal val authenticationApi by lazy { ktorfit.createAuthenticationService() }

    internal val clientsApi by lazy { ktorfit.createClientService() }

    internal val registrationAPi by lazy { ktorfit.createRegistrationService() }

    internal val searchApi by lazy { ktorfit.createSearchService() }

    internal val documentApi by lazy { ktorfit.createDocumentService() }

    internal val runReportApi by lazy { ktorfit.createRunReportService() }

    internal val twoFactorAuthApi by lazy { ktorfit.createTwoFactorAuthService() }

    internal val accountTransfersApi by lazy { ktorfit.createAccountTransfersService() }

    internal val savedCardApi by lazy { ktorfit.createSavedCardService() }

    internal val kycLevel1Api by lazy { ktorfit.createKYCLevel1Service() }

    internal val invoiceApi by lazy { ktorfit.createInvoiceService() }

    internal val userApi by lazy { ktorfit.createUserService() }

    internal val thirdPartyTransferApi by lazy { ktorfit.createThirdPartyTransferService() }

    internal val notificationApi by lazy { ktorfit.createNotificationService() }

    internal val savingsAccountsApi by lazy { ktorfit.createSavingsAccountsService() }

    internal val standingInstructionApi by lazy { ktorfit.createStandingInstructionService() }

    internal val beneficiaryApi by lazy { ktorfit.createBeneficiaryService() }

    class Builder internal constructor() {
        private lateinit var baseURL: String
        private lateinit var httpClient: HttpClient

        fun baseURL(baseURL: String): com.metagridrpt.savmoney.core.network.KtorfitClient.Builder {
            this.baseURL = baseURL
            return this
        }

        fun httpClient(ktorHttpClient: HttpClient): com.metagridrpt.savmoney.core.network.KtorfitClient.Builder {
            this.httpClient = ktorHttpClient
            return this
        }

        fun build(): com.metagridrpt.savmoney.core.network.KtorfitClient {
            val ktorfitBuilder = Ktorfit.Builder()
                .httpClient(httpClient)
                .baseUrl(baseURL)
                .converterFactories(FlowConverterFactory())
                .build()

            return com.metagridrpt.savmoney.core.network.KtorfitClient(ktorfitBuilder)
        }
    }

    companion object {
        fun builder(): com.metagridrpt.savmoney.core.network.KtorfitClient.Builder {
            return com.metagridrpt.savmoney.core.network.KtorfitClient.Builder()
        }
    }
}

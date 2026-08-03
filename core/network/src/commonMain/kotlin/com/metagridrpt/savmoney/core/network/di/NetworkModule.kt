package com.metagridrpt.savmoney.core.network.di

import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.KtorfitClient
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.ktorHttpClient
import com.metagridrpt.savmoney.core.network.utils.BaseURL
import com.metagridrpt.savmoney.core.network.utils.KtorInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import org.koin.dsl.module

val NetworkModule = module {
    single<HttpClient>(KtorClient) {
        val preferencesRepository = get<UserPreferencesRepository>()

        ktorHttpClient.config {
            install(Auth)
            install(KtorInterceptor) {
                getToken = { preferencesRepository.authToken }
            }
        }
    }

    // TODO:: This could be removed, added for testing
    single<HttpClient>(KtorBaseClient) {
        ktorHttpClient.config {
            install(Auth) {
                basic {
                    sendWithoutRequest { true }
                    credentials {
                        BasicAuthCredentials(
                            username = "ktech",
                            password = "password",
                        )
                    }
                }
            }

            defaultRequest {
                header("Fineract-Platform-TenantId", BaseURL.DEFAULT)
                header("Content-Type", "application/json")
                header("Accept", "application/json")
            }
        }
    }

    single<KtorfitClient>(BaseClient) {
        KtorfitClient.builder()
            .httpClient(get(KtorBaseClient))
            .baseURL(BaseURL.url)
            .build()
    }

    single<KtorfitClient>(SelfClient) {
        KtorfitClient.builder()
            .httpClient(get(KtorClient))
            .baseURL(BaseURL.selfServiceUrl)
            .build()
    }

    single {
        FineractApiManager(ktorfitClient = get(BaseClient))
    }

    single {
        SelfServiceApiManager(ktorfitClient = get(SelfClient))
    }
}

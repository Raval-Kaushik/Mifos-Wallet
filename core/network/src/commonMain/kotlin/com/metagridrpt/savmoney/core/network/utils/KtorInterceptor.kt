package com.metagridrpt.savmoney.core.network.utils

import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpClientPlugin
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.util.AttributeKey

class KtorInterceptor(
    private val getToken: () -> String?,
) {
    companion object Plugin : HttpClientPlugin<com.metagridrpt.savmoney.core.network.utils.Config, com.metagridrpt.savmoney.core.network.utils.KtorInterceptor> {
        private const val HEADER_TENANT = "Fineract-Platform-TenantId"
        private const val HEADER_AUTH = "Authorization"
        private const val DEFAULT = com.metagridrpt.savmoney.core.network.utils.BaseURL.DEFAULT

        override val key: AttributeKey<com.metagridrpt.savmoney.core.network.utils.KtorInterceptor> = AttributeKey("KtorInterceptor")

        override fun install(plugin: com.metagridrpt.savmoney.core.network.utils.KtorInterceptor, scope: HttpClient) {
            scope.requestPipeline.intercept(HttpRequestPipeline.State) {
                context.header("Content-Type", "application/json")
                context.header("Accept", "application/json")
                context.header(
                    com.metagridrpt.savmoney.core.network.utils.KtorInterceptor.Plugin.HEADER_TENANT,
                    com.metagridrpt.savmoney.core.network.utils.KtorInterceptor.Plugin.DEFAULT
                )

                plugin.getToken()?.let { token ->
                    if (token.isNotEmpty()) {
                        context.headers[com.metagridrpt.savmoney.core.network.utils.KtorInterceptor.Plugin.HEADER_AUTH] = "Basic $token"
                    }
                }
            }
        }

        override fun prepare(block: com.metagridrpt.savmoney.core.network.utils.Config.() -> Unit): com.metagridrpt.savmoney.core.network.utils.KtorInterceptor {
            val config = com.metagridrpt.savmoney.core.network.utils.Config().apply(block)
            return com.metagridrpt.savmoney.core.network.utils.KtorInterceptor(config.getToken)
        }
    }
}

class Config {
    lateinit var getToken: () -> String?
}

class KtorInterceptorRe(
    private val repository: UserPreferencesRepository,
) {
    companion object Plugin : HttpClientPlugin<com.metagridrpt.savmoney.core.network.utils.ConfigRe, com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe> {
        private const val HEADER_TENANT = "Fineract-Platform-TenantId"
        private const val HEADER_AUTH = "Authorization"
        private const val DEFAULT = com.metagridrpt.savmoney.core.network.utils.BaseURL.DEFAULT

        override val key: AttributeKey<com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe> = AttributeKey("KtorInterceptorRe")

        override fun install(plugin: com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe, scope: HttpClient) {
            val token = plugin.repository.token.value

            scope.requestPipeline.intercept(HttpRequestPipeline.State) {
                context.header("Content-Type", "application/json")
                context.header("Accept", "application/json")
                context.header(
                    com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe.Plugin.HEADER_TENANT,
                    com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe.Plugin.DEFAULT
                )

                token?.let { token ->
                    if (token.isNotEmpty()) {
                        context.headers[com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe.Plugin.HEADER_AUTH] = "Basic $token"
                    }
                }
            }
        }

        override fun prepare(block: com.metagridrpt.savmoney.core.network.utils.ConfigRe.() -> Unit): com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe {
            val config = com.metagridrpt.savmoney.core.network.utils.ConfigRe().apply(block)
            return com.metagridrpt.savmoney.core.network.utils.KtorInterceptorRe(config.repository)
        }
    }
}

class ConfigRe {
    lateinit var repository: UserPreferencesRepository
}

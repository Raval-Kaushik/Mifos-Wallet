package com.metagridrpt.savmoney.core.network

import android.content.Context
import com.metagridrpt.savmoney.core.common.utils.AndroidAESEncryption
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import co.touchlab.kermit.Logger.Companion as KermitLogger

// This variable will hold the application context
private var applicationContext: Context? = null

/**
 * Initialize the network client with the application context
 */
fun initializeNetworkClient(context: Context) {
    applicationContext = context.applicationContext

    // Initialize the AES encryption with the application context
    AndroidAESEncryption.initialize(context.applicationContext)
    KermitLogger.d(tag = "Encryption", messageString = "Encryption initialized for API requests")
}

/**
 * OkHttp interceptor that encrypts request bodies and decrypts response bodies
 */
class OkHttpEncryptionInterceptor : Interceptor {

    companion object {
        // List of endpoints where encryption should be applied
        private val ENCRYPT_PATHS = listOf(
            "/authentication",
            "/user/password",
            "/registration",
            "/clients",
            "/client",
            "/user",
            "/users",
            "/beneficiaries",
            "/savingsaccounts",
            "/standinginstructions",
            "/accounttransfers",
            "/search",
            "/datatables",
        )

        // List of paths that should be excluded from encryption/decryption
        private val EXCLUDED_PATHS = listOf(
            "/logout",
            "/version",
            "/device/registration",
            "/images",
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        if (EXCLUDED_PATHS.any { path.contains(it) }) {
            return chain.proceed(originalRequest)
        }

        val shouldEncrypt = ENCRYPT_PATHS.any { encryptPath ->
            path.startsWith(encryptPath) || path.contains(encryptPath)
        }

        val processedRequest = if (shouldEncrypt) {
            encryptRequest(originalRequest, path)
        } else {
            originalRequest
        }

        val response = chain.proceed(processedRequest)

        return if (shouldEncrypt) {
            decryptResponse(response, path)
        } else {
            response
        }
    }

    private fun decryptResponse(response: Response, path: String): Response {
        val responseBody = response.body ?: return response

        try {
            val encryptedBody = responseBody.string()

            if (encryptedBody.isBlank()) {
                return response.newBuilder()
                    .body("{}".toResponseBody(responseBody.contentType()))
                    .removeHeader("Content-Length")
                    .build()
            }

            val firstChar = encryptedBody.trim().firstOrNull()
            if (firstChar == '{' || firstChar == '[') {
                return response.newBuilder()
                    .body(encryptedBody.toResponseBody(responseBody.contentType()))
                    .removeHeader("Content-Length")
                    .build()
            }

            val decryptedBody = try {
                AndroidAESEncryption.decrypt(encryptedBody)
            } catch (e: Exception) {
                KermitLogger.e(
                    tag = "Decrypted",
                    messageString = "Decryption failed",
                    throwable = e,
                )
                "{}"
            }

            if (!decryptedBody.trim().startsWith("{") && !decryptedBody.trim().startsWith("[")) {
                return response.newBuilder()
                    .body("{}".toResponseBody(responseBody.contentType()))
                    .removeHeader("Content-Length")
                    .build()
            }

            return response.newBuilder()
                .body(decryptedBody.toResponseBody(responseBody.contentType()))
                .removeHeader("Content-Length")
                .header("Content-Type", "application/json")
                .build()
        } catch (e: Exception) {
            KermitLogger.e(
                tag = "Decrypted",
                messageString = "Error processing response",
                throwable = e,
            )
            return response.newBuilder()
                .body("{}".toResponseBody(responseBody.contentType()))
                .removeHeader("Content-Length")
                .header("Content-Type", "application/json")
                .build()
        }
    }

    private fun encryptRequest(request: Request, path: String): Request {
        val requestBody = request.body ?: return request
        val contentType = requestBody.contentType()

        if (contentType?.toString()?.contains("json") != true) {
            return request
        }

        try {
            val buffer = Buffer()
            requestBody.writeTo(buffer)
            val bodyString = buffer.readUtf8()
            val encryptedBody = AndroidAESEncryption.encrypt(bodyString)
            val encryptedRequestBody = encryptedBody.toRequestBody("application/json".toMediaType())

            return request.newBuilder()
                .method(request.method, encryptedRequestBody)
                .header("X-Encryption", "AES")
                .build()
        } catch (e: Exception) {
            KermitLogger.e(
                tag = "Encryption",
                messageString = "Error encrypting request",
                throwable = e,
            )
        }

        return request
    }
}

/**
 * Custom exception for HTTP errors with status code and message
 */
class HttpStatusException(val statusCode: Int, message: String) : IOException(message)

/**
 * Custom interceptor to handle network connectivity issues
 */
private class NetworkErrorInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val request = chain.request()

        try {
            val response = chain.proceed(request)

            // Check for error status codes
            if (!response.isSuccessful) {
                val statusCode = response.code
                val responseBody = response.body?.string()

                // Log the error
                KermitLogger.e(
                    tag = "NetworkError",
                    messageString = "HTTP Error: $statusCode, Response: $responseBody",
                )

                // For 403 errors, extract the message from the response
                if (statusCode == 403 && !responseBody.isNullOrEmpty() &&
                    (responseBody.contains("blocked") || responseBody.contains("not allowed"))
                ) {
                    throw IOException("Transaction not allowed: Account is blocked")
                }

                return buildErrorResponse(response, responseBody)
            }

            return response
        } catch (e: IOException) {
            val path = request.url.encodedPath
            val responseBody = when {
                path.contains("/accounts") -> """{"savingsAccounts":[],"loanAccounts":[],"shareAccounts":[]}"""
                path.contains("/clients") && !path.contains("/accounts") -> """{"pageItems":[],"totalFilteredRecords":0}"""
                path.contains("/user") || path.contains("/authentication") -> """{"username":"","userId":0,"authenticated":false}"""
                else -> """{"status":"offline","message":"Network unavailable","data":{}}"""
            }

            return Response.Builder()
                .code(200)
                .message("No Data Available")
                .protocol(Protocol.HTTP_1_1)
                .request(request)
                .body(responseBody.toResponseBody("application/json".toMediaType()))
                .addHeader("Content-Type", "application/json")
                .build()
        }
    }

    private fun buildErrorResponse(originalResponse: Response, responseBody: String?): Response {
        val bodyContent = responseBody ?: """{"error":"Unknown error"}"""
        return originalResponse.newBuilder()
            .body(bodyContent.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

private fun createTrustAllCerts(): Array<TrustManager> = arrayOf(
    object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    },
)

actual val ktorHttpClient: HttpClient
    get() = HttpClient(OkHttp) {
        engine {
            // Configure OkHttpClient with timeouts and error handling
            preconfigured = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(OkHttpEncryptionInterceptor()) // Add encryption interceptor first
                .addInterceptor(NetworkErrorInterceptor())
                .apply {
                    val isDebugMode =
                        applicationContext?.applicationInfo?.flags?.and(android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
                    if (isDebugMode) {
                        val sslContext = SSLContext.getInstance("TLS")
                        val trustAllCerts = createTrustAllCerts()
                        sslContext.init(null, trustAllCerts, java.security.SecureRandom())
                        sslSocketFactory(
                            sslContext.socketFactory,
                            trustAllCerts[0] as X509TrustManager,
                        )
                        hostnameVerifier { _, _ -> true }
                    } else {
                        // For production: Use system's default SSL validation
                        // No need to set custom sslSocketFactory or hostnameVerifier
                        // Default settings will validate certificates properly

                        // Optionally, you can add certificate pinning for additional security
                        /*
                        certificatePinner(
                            CertificatePinner.Builder()
                                .add("your-api-domain.com", "sha256/your-certificate-pin-hash-here")
                                .build()
                        )
                         */
                    }
                }
                .build()
        }

        install(HttpTimeout) {
            socketTimeoutMillis = 60_000
            requestTimeoutMillis = 60_000
        }

        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    KermitLogger.d(tag = "KtorClient", messageString = message)
                }
            }
        }

        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    explicitNulls = false
                },
            )
        }
    }

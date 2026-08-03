package com.metagridrpt.savmoney.core.network.utils

object BaseURL {
    /*  private const val PROTOCOL_HTTPS = "https://"
      private const val API_ENDPOINT = "venus.mifos.community"
      private const val API_PATH = "/fineract-provider/api/v1/"
     */

    // Local
    /*private const val PROTOCOL_HTTPS = "http://"
    private const val API_ENDPOINT = "192.168.1.18:8443"
    private const val API_PATH = "/fineract-provider/api/v1/"*/
    // Live
    private const val PROTOCOL_HTTPS = "http://"
    private const val API_ENDPOINT = "198.38.84.79:8443"
    private const val API_PATH = "/fineract-provider/api/v1/"

    // self service url
    private const val API_ENDPOINT_SELF = "venus.mifos.community"
    private const val API_PATH_SELF = "/fineract-provider/api/v1/self/"

    const val HEADER_TENANT = "Fineract-Platform-TenantId"
    const val HEADER_AUTH = "Authorization"

    // const val DEFAULT = "venus"
    const val DEFAULT = "default"

    val url: String
        get() = PROTOCOL_HTTPS + API_ENDPOINT + API_PATH

    val selfServiceUrl: String
        get() = PROTOCOL_HTTPS + API_ENDPOINT + API_PATH_SELF
}

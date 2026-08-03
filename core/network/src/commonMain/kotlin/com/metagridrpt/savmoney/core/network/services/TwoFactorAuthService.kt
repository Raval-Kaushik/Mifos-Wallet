package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.twofactor.AccessToken
import com.metagridrpt.savmoney.core.network.model.twofactor.DeliveryMethod
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface TwoFactorAuthService {
    @GET(ApiEndPoints.TWOFACTOR)
    suspend fun deliveryMethods(): Flow<List<DeliveryMethod>>

    @POST(ApiEndPoints.TWOFACTOR)
    suspend fun requestOTP(@Query("deliveryMethod") deliveryMethod: String): Flow<String>

    @POST(ApiEndPoints.TWOFACTOR + "/validate")
    suspend fun validateToken(@Query("token") token: String): Flow<AccessToken>
}

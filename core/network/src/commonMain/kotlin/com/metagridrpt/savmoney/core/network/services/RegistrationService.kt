package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.entity.register.RegisterPayload
import com.metagridrpt.savmoney.core.network.model.entity.register.UserVerify
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST

interface RegistrationService {
    @POST(ApiEndPoints.REGISTRATION)
    suspend fun registerUser(@Body registerPayload: RegisterPayload)

    @POST(ApiEndPoints.REGISTRATION + "/user")
    suspend fun verifyUser(@Body userVerify: UserVerify)

    @POST("device/registration")
    suspend fun registerDevice(@Body request: com.metagridrpt.savmoney.core.network.services.DeviceRegistrationRequest): Unit
}

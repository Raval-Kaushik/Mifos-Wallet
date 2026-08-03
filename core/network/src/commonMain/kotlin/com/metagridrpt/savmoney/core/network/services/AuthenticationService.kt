package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.entity.authentication.AuthenticationPayload
import com.metagridrpt.savmoney.core.network.model.entity.user.User
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST

interface AuthenticationService {
    @POST(ApiEndPoints.AUTHENTICATION)
    suspend fun authenticate(@Body authPayload: AuthenticationPayload): User
}

package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.network.model.entity.register.RegisterPayload
import com.metagridrpt.savmoney.core.network.model.entity.register.UserVerify

interface RegistrationRepository {
    suspend fun registerUser(registerPayload: RegisterPayload): DataState<Unit>

    suspend fun verifyUser(userVerify: UserVerify): DataState<Unit>
}

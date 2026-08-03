package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.network.model.twofactor.AccessToken
import com.metagridrpt.savmoney.core.network.model.twofactor.DeliveryMethod
import kotlinx.coroutines.flow.Flow

interface TwoFactorAuthRepository {
    suspend fun deliveryMethods(): Flow<DataState<List<DeliveryMethod>>>

    suspend fun requestOTP(deliveryMethod: String): Flow<DataState<String>>

    suspend fun validateToken(token: String): Flow<DataState<AccessToken>>
}

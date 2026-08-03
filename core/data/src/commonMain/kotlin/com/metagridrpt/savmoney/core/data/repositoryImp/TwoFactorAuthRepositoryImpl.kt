package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.TwoFactorAuthRepository
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.twofactor.AccessToken
import com.metagridrpt.savmoney.core.network.model.twofactor.DeliveryMethod
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class TwoFactorAuthRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : TwoFactorAuthRepository {
    override suspend fun deliveryMethods(): Flow<DataState<List<DeliveryMethod>>> {
        return apiManager.twoFactorAuthApi.deliveryMethods().asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun requestOTP(deliveryMethod: String): Flow<DataState<String>> {
        return apiManager.twoFactorAuthApi
            .requestOTP(deliveryMethod)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun validateToken(token: String): Flow<DataState<AccessToken>> {
        return apiManager.twoFactorAuthApi.validateToken(token).asDataStateFlow().flowOn(ioDispatcher)
    }
}

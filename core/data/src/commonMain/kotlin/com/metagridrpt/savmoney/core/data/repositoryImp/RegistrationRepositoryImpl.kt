package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.RegistrationRepository
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.entity.register.RegisterPayload
import com.metagridrpt.savmoney.core.network.model.entity.register.UserVerify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class RegistrationRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : RegistrationRepository {
    override suspend fun registerUser(registerPayload: RegisterPayload): DataState<Unit> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.registrationAPi.registerUser(registerPayload)
            }
            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun verifyUser(userVerify: UserVerify): DataState<Unit> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.registrationAPi.verifyUser(userVerify)
            }
            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

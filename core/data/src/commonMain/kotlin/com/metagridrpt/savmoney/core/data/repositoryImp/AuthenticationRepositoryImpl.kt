package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.mapper.toUserInfo
import com.metagridrpt.savmoney.core.data.repository.AuthenticationRepository
import com.metagridrpt.savmoney.core.model.user.UserInfo
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.model.entity.authentication.AuthenticationPayload
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class AuthenticationRepositoryImpl(
    private val apiManager: SelfServiceApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : AuthenticationRepository {
    override suspend fun authenticate(username: String, password: String): DataState<UserInfo> {
        return try {
            val payload = AuthenticationPayload(username, password)

            val result = withContext(ioDispatcher) {
                apiManager.authenticationApi.authenticate(payload)
            }

            DataState.Success(result.toUserInfo())
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

package com.metagridrpt.savmoney.core.domain

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.AuthenticationRepository
import com.metagridrpt.savmoney.core.data.repository.ClientRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.user.UserInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class LoginUseCase(
    private val repository: AuthenticationRepository,
    private val clientRepository: ClientRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(username: String, password: String): DataState<UserInfo> {
        val result = withContext(ioDispatcher) {
            repository.authenticate(username, password)
        }

        return when (result) {
            is DataState.Loading -> DataState.Loading
            is DataState.Error -> DataState.Error(Exception("Invalid credentials"))
            is DataState.Success -> {
                if (result.data.clients.isEmpty()) {
                    return DataState.Error(Exception("No clients found"))
                }
                updateUserInfo(result.data)
            }
        }
    }

    private suspend fun updateUserInfo(userInfo: UserInfo): DataState<UserInfo> {
        val updateResult = withContext(ioDispatcher) {
            userPreferencesRepository.updateToken(userInfo.base64EncodedAuthenticationKey)
        }

        return when (updateResult) {
            is DataState.Success -> updateClientInfo(userInfo)
            is DataState.Error -> DataState.Error(Exception("Something went wrong"))
            is DataState.Loading -> DataState.Loading
        }
    }

    private suspend fun updateClientInfo(userInfo: UserInfo): DataState<UserInfo> {
        val clientInfo = withContext(ioDispatcher) {
            clientRepository.getClient(userInfo.clients.first())
        }

        return when (clientInfo) {
            is DataState.Success -> {
                withContext(ioDispatcher) {
                    userPreferencesRepository.updateClientInfo(clientInfo.data)
                    userPreferencesRepository.updateUserInfo(userInfo)
                }

                DataState.Success(userInfo)
            }

            is DataState.Error -> {
                userPreferencesRepository.logOut()
                DataState.Error(Exception("No client found"))
            }

            is DataState.Loading -> DataState.Loading
        }
    }
}

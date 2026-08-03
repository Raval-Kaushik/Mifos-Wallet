package com.metagridrpt.savmoney.core.datastore

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.account.DefaultAccount
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.client.UpdatedClient
import com.metagridrpt.savmoney.core.model.user.UserInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class UserPreferencesRepositoryImpl(
    private val preferenceManager: UserPreferencesDataSource,
    private val ioDispatcher: CoroutineDispatcher,
    unconfinedDispatcher: CoroutineDispatcher,
) : UserPreferencesRepository {
    private val unconfinedScope = CoroutineScope(unconfinedDispatcher)

    override val userInfo: Flow<UserInfo>
        get() = preferenceManager.userInfo.flowOn(ioDispatcher)

    override val token: StateFlow<String?>
        get() = preferenceManager.token.stateIn(
            scope = unconfinedScope,
            initialValue = null,
            started = SharingStarted.Eagerly,
        )

    override val client: StateFlow<Client?>
        get() = preferenceManager.clientInfo.stateIn(
            scope = unconfinedScope,
            initialValue = null,
            started = SharingStarted.Eagerly,
        )

    override val clientId: StateFlow<Long?>
        get() = preferenceManager.clientId.stateIn(
            scope = unconfinedScope,
            initialValue = null,
            started = SharingStarted.Eagerly,
        )

    override val authToken: String?
        get() = preferenceManager.getAuthToken()

    override val defaultAccount: StateFlow<DefaultAccount?>
        get() = preferenceManager.defaultAccount.stateIn(
            scope = unconfinedScope,
            initialValue = null,
            started = SharingStarted.Eagerly,
        )

    override val defaultAccountId: StateFlow<Long?>
        get() = preferenceManager.defaultAccount
            .map { it?.accountId }.stateIn(
                scope = unconfinedScope,
                initialValue = null,
                started = SharingStarted.Eagerly,
            )

    override val kycLevel: StateFlow<Int>
        get() = preferenceManager.kycLevel.stateIn(
            scope = unconfinedScope,
            initialValue = 0,
            started = SharingStarted.Eagerly,
        )

    override val isBiometricEnabled: Flow<Boolean>
        get() = preferenceManager.isBiometricEnabled.flowOn(ioDispatcher)

    override suspend fun updateDefaultAccount(account: DefaultAccount): DataState<Unit> {
        return try {
            val result = preferenceManager.updateDefaultAccount(account)

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateToken(token: String): DataState<Unit> {
        return try {
            val result = preferenceManager.updateAuthToken(token)

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateClientInfo(client: Client): DataState<Unit> {
        return try {
            val result = preferenceManager.updateClientInfo(client)

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateClientProfile(client: UpdatedClient): DataState<Unit> {
        return try {
            val result = preferenceManager.updateClientProfile(client)
            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateKycLevel(level: Int): DataState<Unit> {
        return try {
            val result = preferenceManager.updateKycLevel(level)
            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateUserInfo(user: UserInfo): DataState<Unit> {
        return try {
            val result = preferenceManager.updateUserInfo(user)

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        preferenceManager.setBiometricEnabled(enabled)
    }

    override suspend fun logOut() {
        preferenceManager.clearInfo()
    }
}

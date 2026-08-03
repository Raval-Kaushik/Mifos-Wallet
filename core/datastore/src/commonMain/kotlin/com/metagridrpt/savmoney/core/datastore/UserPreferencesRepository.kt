package com.metagridrpt.savmoney.core.datastore

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.account.DefaultAccount
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.client.UpdatedClient
import com.metagridrpt.savmoney.core.model.user.UserInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface UserPreferencesRepository {
    val userInfo: Flow<UserInfo>
    val token: StateFlow<String?>
    val client: StateFlow<Client?>
    val clientId: StateFlow<Long?>
    val authToken: String?
    val defaultAccount: StateFlow<DefaultAccount?>
    val defaultAccountId: StateFlow<Long?>
    val kycLevel: StateFlow<Int>
    val isBiometricEnabled: Flow<Boolean>

    suspend fun updateToken(token: String): DataState<Unit>
    suspend fun updateUserInfo(user: UserInfo): DataState<Unit>
    suspend fun updateClientInfo(client: Client): DataState<Unit>
    suspend fun updateClientProfile(client: UpdatedClient): DataState<Unit>
    suspend fun updateDefaultAccount(account: DefaultAccount): DataState<Unit>
    suspend fun updateKycLevel(level: Int): DataState<Unit>
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun logOut(): Unit
}

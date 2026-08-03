package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.mapper.toEntity
import com.metagridrpt.savmoney.core.data.repository.UserRepository
import com.metagridrpt.savmoney.core.model.user.NewUser
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.CommonResponse
import com.metagridrpt.savmoney.core.network.model.GenericResponse
import com.metagridrpt.savmoney.core.network.model.entity.UserWithRole
import com.metagridrpt.savmoney.core.network.model.entity.user.UpdateUserEntityPassword
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class UserRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : UserRepository {
    override suspend fun getUsers(): Flow<DataState<List<UserWithRole>>> {
        return apiManager.userApi.users().asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun getUser(): Flow<DataState<UserWithRole>> {
        return apiManager.userApi.getUser().asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun createUser(newUser: NewUser): DataState<Int> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.userApi.createUser(newUser.toEntity())
            }

            DataState.Success(result.resourceId)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateUser(
        userId: Int,
        updatedUser: NewUser,
    ): Flow<DataState<GenericResponse>> {
        return apiManager.userApi
            .updateUser(userId, updatedUser.toEntity())
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun updateUserPassword(userId: Long, oldPassword: String, password: String): DataState<String> {
        return try {
            apiManager.userApi.updateUserPassword(
                userId = userId,
                updateUserEntity = UpdateUserEntityPassword(oldPassword, password, password),
            )

            DataState.Success("Password updated successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun deleteUser(userId: Int): DataState<CommonResponse> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.userApi.deleteUser(userId)
            }

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun assignClientToUser(userId: Int, clientId: Int): DataState<Unit> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.userApi.assignClientToUser(userId, mapOf("clients" to listOf(clientId)))
            }

            DataState.Success(Unit)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.user.NewUser
import com.metagridrpt.savmoney.core.network.model.CommonResponse
import com.metagridrpt.savmoney.core.network.model.GenericResponse
import com.metagridrpt.savmoney.core.network.model.entity.UserWithRole
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<DataState<List<UserWithRole>>>

    suspend fun getUser(): Flow<DataState<UserWithRole>>

    suspend fun createUser(newUser: NewUser): DataState<Int>

    suspend fun updateUser(userId: Int, updatedUser: NewUser): Flow<DataState<GenericResponse>>

    suspend fun updateUserPassword(userId: Long, oldPassword: String, password: String): DataState<String>

    suspend fun deleteUser(userId: Int): DataState<CommonResponse>

    suspend fun assignClientToUser(userId: Int, clientId: Int): DataState<Unit>
}

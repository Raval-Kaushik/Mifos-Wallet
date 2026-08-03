package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.CommonResponse
import com.metagridrpt.savmoney.core.network.model.GenericResponse
import com.metagridrpt.savmoney.core.network.model.entity.UserWithRole
import com.metagridrpt.savmoney.core.network.model.entity.user.NewUserEntity
import com.metagridrpt.savmoney.core.network.model.entity.user.UpdateUserEntityPassword
import com.metagridrpt.savmoney.core.network.model.entity.user.UpdateUserPasswordResponse
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.coroutines.flow.Flow

interface UserService {
    @GET(ApiEndPoints.USER)
    suspend fun users(): Flow<List<UserWithRole>>

    @POST(ApiEndPoints.USER)
    suspend fun createUser(@Body user: NewUserEntity): CommonResponse

    @PUT(ApiEndPoints.USER + "/{userId}")
    suspend fun updateUser(
        @Path("userId") userId: Int,
        @Body updateUserEntity: NewUserEntity,
    ): Flow<GenericResponse>

    @PUT(ApiEndPoints.USER + "/{userId}")
    suspend fun updateUserPassword(
        @Path("userId") userId: Long,
        @Body updateUserEntity: UpdateUserEntityPassword,
    ): UpdateUserPasswordResponse

    @DELETE(ApiEndPoints.USER + "/{userId}")
    suspend fun deleteUser(
        @Path("userId") userId: Int,
    ): CommonResponse

    @GET("self/userdetails")
    suspend fun getUser(): Flow<UserWithRole>

    @PUT(ApiEndPoints.USER + "/{userId}")
    suspend fun assignClientToUser(
        @Path("userId") userId: Int,
        @Body clients: Map<String, List<Int>>,
    )
}

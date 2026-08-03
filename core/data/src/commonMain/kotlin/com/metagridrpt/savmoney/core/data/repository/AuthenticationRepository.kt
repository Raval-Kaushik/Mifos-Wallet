package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.user.UserInfo

interface AuthenticationRepository {
    suspend fun authenticate(username: String, password: String): DataState<UserInfo>
}

package com.metagridrpt.savmoney.core.model.user

import com.metagridrpt.savmoney.core.model.client.Client

data class UserData(
    val token: String,
    val name: String,
    val username: String,
    val email: String,
    val mobileNo: String,
    val userId: Int,
    val clientId: Int,
    val clientVpa: String,
    val accountId: Int,
    val firebaseRegId: String,
    val client: Client,
    val user: UserInfo,
)

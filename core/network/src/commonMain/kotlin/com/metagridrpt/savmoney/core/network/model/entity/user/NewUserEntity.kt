package com.metagridrpt.savmoney.core.network.model.entity.user

import kotlinx.serialization.Serializable

@Serializable
class NewUserEntity(
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String,
    val password: String,
    val officeId: Int,
    val roles: ArrayList<Int>,
    val sendPasswordToEmail: Boolean,
    val isSelfServiceUser: Boolean,
    val repeatPassword: String,
)

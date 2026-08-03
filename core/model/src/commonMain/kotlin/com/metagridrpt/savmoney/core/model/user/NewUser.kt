package com.metagridrpt.savmoney.core.model.user

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
class NewUser(
    val username: String,
    val firstname: String,
    val lastname: String,
    val email: String,
    val password: String,
) : Parcelable

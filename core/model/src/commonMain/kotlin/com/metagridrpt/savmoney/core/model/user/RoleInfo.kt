package com.metagridrpt.savmoney.core.model.user

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class RoleInfo(
    val id: String,
    val name: String,
    val description: String,
    val disabled: Boolean,
) : Parcelable

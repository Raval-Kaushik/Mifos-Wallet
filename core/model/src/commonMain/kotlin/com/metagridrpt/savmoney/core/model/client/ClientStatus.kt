package com.metagridrpt.savmoney.core.model.client

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

@Parcelize
data class ClientStatus(
    val id: Int = 0,
    val code: String = "",
    val value: String = "",
) : Parcelable

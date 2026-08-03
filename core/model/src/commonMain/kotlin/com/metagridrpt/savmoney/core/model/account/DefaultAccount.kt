package com.metagridrpt.savmoney.core.model.account

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class DefaultAccount(
    val accountId: Long,
    val accountNo: String,
) : Parcelable {
    companion object {
        val DEFAULT = DefaultAccount(
            accountId = 0,
            accountNo = "",
        )
    }
}

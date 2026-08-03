package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class DepositType(
    val id: Int,
    val code: String,
    val value: String,
) : Parcelable {
    val isRecurring: Boolean
        get() = ServerTypes.RECURRING.id == id
    val endpoint: String
        get() = ServerTypes.fromId(
            id!!,
        ).endpoint
    val serverType: ServerTypes
        get() = ServerTypes.fromId(
            id!!,
        )

    enum class ServerTypes(val id: Int, val code: String, val endpoint: String) {
        SAVINGS(id = 100, code = "depositAccountType.savingsDeposit", endpoint = "savingsaccounts"),
        FIXED(id = 200, code = "depositAccountType.fixedDeposit", endpoint = "savingsaccounts"),
        RECURRING(
            id = 300,
            code = "depositAccountType.recurringDeposit",
            endpoint = "recurringdepositaccounts",
        ),
        ;

        companion object {
            fun fromId(id: Int): ServerTypes {
                for (type in entries) {
                    if (type.id == id) {
                        return type
                    }
                }
                return ServerTypes.SAVINGS
            }
        }
    }
}

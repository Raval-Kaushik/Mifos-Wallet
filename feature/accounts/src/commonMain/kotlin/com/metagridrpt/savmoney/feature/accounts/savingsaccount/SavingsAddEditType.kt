package com.metagridrpt.savmoney.feature.accounts.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

sealed class SavingsAddEditType : Parcelable {

    abstract val savingsAccountId: Long?

    @Parcelize
    data object AddItem : SavingsAddEditType() {
        override val savingsAccountId: Long?
            get() = null
    }

    @Parcelize
    data class EditItem(
        override val savingsAccountId: Long,
    ) : SavingsAddEditType()
}

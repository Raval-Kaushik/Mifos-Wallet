package com.metagridrpt.savmoney.feature.accounts.beneficiary

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize

sealed class BeneficiaryAddEditType : Parcelable {

    abstract val beneficiary: String?

    @Parcelize
    data object AddItem : BeneficiaryAddEditType() {
        override val beneficiary: String?
            get() = null
    }

    @Parcelize
    data class EditItem(
        override val beneficiary: String,
    ) : BeneficiaryAddEditType()
}

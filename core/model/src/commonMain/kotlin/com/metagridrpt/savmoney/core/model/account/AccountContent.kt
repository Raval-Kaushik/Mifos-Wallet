package com.metagridrpt.savmoney.core.model.account

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.model.beneficiary.Beneficiary

@Parcelize
data class AccountContent(
    val accounts: List<Account>,
    val beneficiaries: List<Beneficiary>,
) : Parcelable

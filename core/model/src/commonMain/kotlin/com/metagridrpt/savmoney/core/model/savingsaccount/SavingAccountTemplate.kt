package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class SavingAccountTemplate(
    val clientId: String,
    val clientName: String,
    val nominalAnnualInterestRate: Double,
    val withdrawalFeeForTransfers: Boolean,
    val allowOverdraft: Boolean,
    val enforceMinRequiredBalance: Boolean,
    val lienAllowed: Boolean,
    val withHoldTax: Boolean,
    val isDormancyTrackingActive: Boolean,
    val productOptions: List<com.metagridrpt.savmoney.core.model.savingsaccount.SavingProductOption>,
    val chargeOptions: List<SavingCharge> = emptyList(),
) : Parcelable

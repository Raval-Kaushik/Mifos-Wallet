package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class CreateNewSavingEntity(
    val clientId: String,
    val productId: Long,
    val nominalAnnualInterestRate: Double,
    val minRequiredOpeningBalance: Long,
    val withdrawalFeeForTransfers: Boolean,
    val allowOverdraft: Boolean,
    val overdraftLimit: String,
    val enforceMinRequiredBalance: Boolean,
    val withHoldTax: Boolean,
    val externalId: String,
    val submittedOnDate: String,
    val locale: String,
    val dateFormat: String,
) : Parcelable

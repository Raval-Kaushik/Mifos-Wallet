package com.metagridrpt.savmoney.core.model.savingsaccount

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class SavingCharge(
    val chargeId: Long? = null,
    val name: String,
    val active: Boolean,
    val penalty: Boolean,
    val freeWithdrawal: Boolean,
    val isPaymentType: Boolean,
    val freeWithdrawalChargeFrequency: Int,
    val restartFrequency: Int,
    val restartFrequencyEnum: Int,
    val amount: Double,
    val chargeTimeType: ChargeTimeType,
    val chargeAppliesTo: ChargeAppliesTo,
    val chargeCalculationType: ChargeCalculationType,
    val chargePaymentMode: ChargePaymentMode,
    val feeOnMonthDay: List<Int>,
    val feeInterval: Int,
) : Parcelable

@Parcelize
@Serializable
data class ChargeTimeType(
    val id: Int,
    val code: String,
    val value: String,
) : Parcelable

@Parcelize
@Serializable
data class ChargeAppliesTo(
    val id: Int,
    val code: String,
    val value: String,
) : Parcelable

@Parcelize
@Serializable
data class ChargeCalculationType(
    val id: Int,
    val code: String,
    val value: String,
) : Parcelable

@Parcelize
@Serializable
data class ChargePaymentMode(
    val id: Int,
    val code: String,
    val value: String,
) : Parcelable

package com.metagridrpt.savmoney.core.model.standinginstruction

import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class SIUpdatePayload(
    val priority: Long,
    val status: Long,
    val locale: String,
    val validFrom: String,
    val validTill: String,
    val dateFormat: String,
) : Parcelable

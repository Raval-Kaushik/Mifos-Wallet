package com.metagridrpt.savmoney.core.model.savedcards

import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class SavedCard(
    val id: Long = 0,
    @SerialName("client_id")
    val clientId: Long,
    val firstName: String,
    val lastName: String,
    val cardNumber: String,
    val cvv: String,
    val expiryDate: String,
    val backgroundColor: String,
    @SerialName("created_at")
    val createdAt: List<Long>,
    @SerialName("updated_at")
    val updatedAt: List<Long>,
) : Parcelable {
    @IgnoredOnParcel
    val fullName = "$firstName $lastName"

    @IgnoredOnParcel
    val formattedExpiryDate: String
        get() = "${expiryDate.substring(0, 2)}/${expiryDate.substring(2, 4)}"

    @IgnoredOnParcel
    val maskedCvv: String
        get() = "*".repeat(cvv.length)
}

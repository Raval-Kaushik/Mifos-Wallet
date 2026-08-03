package com.metagridrpt.savmoney.core.model.savedcards

import kotlinx.serialization.Serializable

@Serializable
data class CardPayload(
    val firstName: String,
    val lastName: String,
    val cardNumber: String,
    val cvv: String,
    val expiryDate: String,
    val backgroundColor: String? = null,
)

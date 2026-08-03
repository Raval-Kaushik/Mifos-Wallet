package com.metagridrpt.savmoney.core.network.model.entity

import kotlinx.serialization.Serializable

@Serializable
data class Page<T>(
    val totalFilteredRecords: Int = 0,
    val pageItems: List<T> = emptyList(),
)

package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.model.utils.CurrencyCode
import com.metagridrpt.savmoney.core.model.utils.Locale
import kotlinx.coroutines.flow.StateFlow

interface LocalAssetRepository {
    val localeList: StateFlow<List<Locale>>

    val currencyList: StateFlow<List<CurrencyCode>>
}

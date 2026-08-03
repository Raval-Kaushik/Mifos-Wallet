package com.metagridrpt.savmoney.core.data.repositoryImp

import co.touchlab.kermit.Logger
import com.metagridrpt.savmoney.core.data.repository.LocalAssetRepository
import com.metagridrpt.savmoney.core.data.util.SAMPLE_CURRENCY
import com.metagridrpt.savmoney.core.data.util.SAMPLE_LOCALE
import com.metagridrpt.savmoney.core.model.utils.CurrencyCode
import com.metagridrpt.savmoney.core.model.utils.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class LocalAssetRepositoryImpl(
    private val ioDispatcher: CoroutineDispatcher,
    unconfinedDispatcher: CoroutineDispatcher,
    private val networkJson: Json,
) : LocalAssetRepository {
    private val coroutineScope = CoroutineScope(unconfinedDispatcher)

    override val localeList: StateFlow<List<Locale>>
        get() = flow {
            val data = withContext(ioDispatcher) {
                networkJson.decodeFromString<List<Locale>>(SAMPLE_LOCALE)
            }

            emit(data)
        }.catch {
            Logger.e(it) { "Error while fetching locale list" }
        }.stateIn(
            scope = coroutineScope,
            initialValue = emptyList(),
            started = SharingStarted.Eagerly,
        )

    override val currencyList: StateFlow<List<CurrencyCode>>
        get() = flow {
            val data = withContext(ioDispatcher) {
                networkJson.decodeFromString<List<CurrencyCode>>(SAMPLE_CURRENCY)
            }

            emit(data)
        }.catch {
            Logger.e(it) { "Error while fetching currency list" }
        }.stateIn(
            scope = coroutineScope,
            initialValue = emptyList(),
            started = SharingStarted.Eagerly,
        )
}

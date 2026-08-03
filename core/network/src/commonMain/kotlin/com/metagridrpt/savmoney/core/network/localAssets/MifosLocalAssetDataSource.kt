package com.metagridrpt.savmoney.core.network.localAssets

import com.metagridrpt.savmoney.core.network.model.entity.signup.City
import com.metagridrpt.savmoney.core.network.model.entity.signup.Country
import com.metagridrpt.savmoney.core.network.model.entity.signup.State
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.serialization.json.Json

class MifosLocalAssetDataSource(
    private val ioDispatcher: CoroutineDispatcher,
    private val networkJson: Json,
) : com.metagridrpt.savmoney.core.network.localAssets.LocalAssetDataSource {

    override suspend fun getCountries(): List<Country> {
        return emptyList()
    }

    override suspend fun getStateList(): List<State> {
        return emptyList()
    }

    override suspend fun getBanks(): List<String> {
        return emptyList()
    }

    override suspend fun getCities(): List<City> {
        return emptyList()
    }

    @Suppress("UnusedPrivateProperty")
    companion object {
        private const val COUNTRIES_ASSET = "countries.json"
        private const val STATES_ASSET = "states.json"
        private const val CITIES_ASSET = "cities.json"
        private const val BANKS_ASSET = "banks.json"
        private const val COUNTRIES_TO_CITIES_ASSET = "countriesToCities.json"
    }
}

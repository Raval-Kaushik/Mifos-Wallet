package com.metagridrpt.savmoney.core.network.localAssets

import com.metagridrpt.savmoney.core.network.model.entity.signup.City
import com.metagridrpt.savmoney.core.network.model.entity.signup.Country
import com.metagridrpt.savmoney.core.network.model.entity.signup.State

interface LocalAssetDataSource {

    suspend fun getCountries(): List<Country>

    suspend fun getStateList(): List<State>

    suspend fun getBanks(): List<String>

    suspend fun getCities(): List<City>
}

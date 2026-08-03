package com.metagridrpt.savmoney.core.datastore.di

import com.metagridrpt.savmoney.core.common.MifosDispatchers
import com.metagridrpt.savmoney.core.datastore.UserPreferencesDataSource
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepositoryImpl
import com.russhwolf.settings.Settings
import org.koin.core.qualifier.named
import org.koin.dsl.module

val PreferencesModule = module {
    factory<Settings> { Settings() }
    // Use the IO dispatcher name - MifosDispatchers.IO.name
    factory { UserPreferencesDataSource(get(), get(named(MifosDispatchers.IO.name))) }

    single<UserPreferencesRepository> {
        UserPreferencesRepositoryImpl(
            preferenceManager = get(),
            ioDispatcher = get(named(MifosDispatchers.IO.name)),
            unconfinedDispatcher = get(named(MifosDispatchers.Unconfined.name)),
        )
    }
}

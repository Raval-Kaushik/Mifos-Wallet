package com.metagridrpt.savmoney.core.datastore.di

import com.metagridrpt.savmoney.core.datastore.PreferencesHelper
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val CoreDataStoreModule = module {

    factory {
        PreferencesHelper(context = androidContext())
    }
}

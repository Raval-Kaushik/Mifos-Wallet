package com.metagridrpt.savmoney.core.network.di

import com.metagridrpt.savmoney.core.network.localAssets.JvmLocalAssetManager
import com.metagridrpt.savmoney.core.network.localAssets.LocalAssetManager
import org.koin.dsl.module

val LocalModule = module {
    single<LocalAssetManager> {
        JvmLocalAssetManager
    }
}

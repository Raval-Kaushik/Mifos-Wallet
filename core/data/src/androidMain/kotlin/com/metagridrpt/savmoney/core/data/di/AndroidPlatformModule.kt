package com.metagridrpt.savmoney.core.data.di

import com.metagridrpt.savmoney.core.common.MifosDispatchers
import com.metagridrpt.savmoney.core.data.util.ConnectivityManagerNetworkMonitor
import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneBroadcastMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val AndroidDataModule = module {
    single<NetworkMonitor> {
        ConnectivityManagerNetworkMonitor(androidContext(), get(named(MifosDispatchers.IO.name)))
    }

    single<TimeZoneMonitor> {
        TimeZoneBroadcastMonitor(
            context = androidContext(),
            appScope = get(named("ApplicationScope")),
            ioDispatcher = get(named(MifosDispatchers.IO.name)),
        )
    }

    single {
        AndroidPlatformDependentDataModule(
            context = androidContext(),
            dispatcher = get(named(MifosDispatchers.IO.name)),
            scope = get(named("ApplicationScope")),
        )
    }
}

actual val platformModule: Module = AndroidDataModule

actual val getPlatformDataModule: PlatformDependentDataModule
    get() = org.koin.core.context.GlobalContext.get().get()

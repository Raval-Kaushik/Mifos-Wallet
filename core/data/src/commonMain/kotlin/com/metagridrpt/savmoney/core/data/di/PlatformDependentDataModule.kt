package com.metagridrpt.savmoney.core.data.di

import com.metagridrpt.savmoney.core.data.util.NetworkMonitor
import com.metagridrpt.savmoney.core.data.util.TimeZoneMonitor
import org.koin.core.module.Module

interface PlatformDependentDataModule {
    val networkMonitor: NetworkMonitor

    val timeZoneMonitor: TimeZoneMonitor
}

expect val platformModule: Module

expect val getPlatformDataModule: PlatformDependentDataModule

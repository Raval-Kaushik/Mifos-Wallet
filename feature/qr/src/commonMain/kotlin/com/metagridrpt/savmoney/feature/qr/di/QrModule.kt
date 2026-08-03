package com.metagridrpt.savmoney.feature.qr.di

import com.metagridrpt.savmoney.feature.qr.ScanQrViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val QrModule = module {
    viewModelOf(::ScanQrViewModel)
}

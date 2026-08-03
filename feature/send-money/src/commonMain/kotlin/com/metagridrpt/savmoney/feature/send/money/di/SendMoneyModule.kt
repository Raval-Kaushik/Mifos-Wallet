package com.metagridrpt.savmoney.feature.send.money.di

import com.metagridrpt.savmoney.feature.send.money.ScannerModule
import com.metagridrpt.savmoney.feature.send.money.SendMoneyViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val SendMoneyModule = module {
    includes(ScannerModule)
    viewModelOf(::SendMoneyViewModel)
}

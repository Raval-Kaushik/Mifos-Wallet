package com.metagridrpt.savmoney.feature.request.money.di

import com.metagridrpt.savmoney.feature.request.money.ShowQrViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val RequestMoneyModule = module {
    viewModelOf(::ShowQrViewModel)
}

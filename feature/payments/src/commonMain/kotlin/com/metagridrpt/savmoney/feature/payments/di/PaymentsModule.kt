package com.metagridrpt.savmoney.feature.payments.di

import com.metagridrpt.savmoney.feature.payments.TransferViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val PaymentsModule = module {
    viewModelOf(::TransferViewModel)
}

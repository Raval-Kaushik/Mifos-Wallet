package com.metagridrpt.savmoney.feature.make.transfer.di

import com.metagridrpt.savmoney.feature.make.transfer.MakeTransferViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val MakeTransferModule = module {
    viewModelOf(::MakeTransferViewModel)
}

package com.metagridrpt.savmoney.feature.home.di

import com.metagridrpt.savmoney.feature.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val HomeModule = module {
    viewModelOf(::HomeViewModel)
}

package com.metagridrpt.savmoney.feature.settings.di

import com.metagridrpt.savmoney.feature.settings.SettingsViewModel
import com.metagridrpt.savmoney.feature.settings.disablereason.DisableReasonViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val SettingsModule = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::DisableReasonViewModel)
}

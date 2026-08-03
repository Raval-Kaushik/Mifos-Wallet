package com.metagridrpt.savmoney.feature.notification.di

import com.metagridrpt.savmoney.feature.notification.NotificationSettingViewModel
import com.metagridrpt.savmoney.feature.notification.NotificationViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val NotificationModule = module {
    viewModelOf(::NotificationViewModel)
    viewModelOf(::NotificationSettingViewModel)
}

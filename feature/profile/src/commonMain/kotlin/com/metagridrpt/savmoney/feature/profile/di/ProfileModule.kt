package com.metagridrpt.savmoney.feature.profile.di

import com.metagridrpt.savmoney.feature.profile.ProfileViewModel
import com.metagridrpt.savmoney.feature.profile.edit.EditProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val ProfileModule = module {
    viewModelOf(::ProfileViewModel)
    viewModelOf(::EditProfileViewModel)
}

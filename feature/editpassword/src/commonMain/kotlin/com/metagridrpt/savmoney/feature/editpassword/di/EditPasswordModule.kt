package com.metagridrpt.savmoney.feature.editpassword.di

import com.metagridrpt.savmoney.feature.editpassword.EditPasswordViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val EditPasswordModule = module {
    viewModelOf(::EditPasswordViewModel)
}

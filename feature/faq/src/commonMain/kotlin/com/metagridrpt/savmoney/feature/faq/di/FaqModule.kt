package com.metagridrpt.savmoney.feature.faq.di

import com.metagridrpt.savmoney.feature.faq.FAQViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val FaqModule = module {
    viewModelOf(::FAQViewModel)
}

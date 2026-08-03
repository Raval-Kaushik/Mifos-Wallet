package com.metagridrpt.savmoney.feature.kyc.di

import com.metagridrpt.savmoney.feature.kyc.KYCDescriptionViewModel
import com.metagridrpt.savmoney.feature.kyc.KYCLevel1ViewModel
import com.metagridrpt.savmoney.feature.kyc.KYCLevel2ViewModel
import com.metagridrpt.savmoney.feature.kyc.KYCLevel3ViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val KYCModule = module {
    viewModelOf(::KYCDescriptionViewModel)
    viewModelOf(::KYCLevel1ViewModel)
    viewModelOf(::KYCLevel2ViewModel)
    viewModelOf(::KYCLevel3ViewModel)
}

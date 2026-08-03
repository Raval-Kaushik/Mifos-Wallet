package com.metagridrpt.savmoney.feature.merchants.di

import com.metagridrpt.savmoney.feature.merchants.MerchantTransferViewModel
import com.metagridrpt.savmoney.feature.merchants.MerchantViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val MerchantsModule = module {
    viewModel {
        MerchantViewModel(
            savedStateHandle = get(),
            savingsAccountRepository = get(),
        )
    }
    viewModelOf(::MerchantTransferViewModel)
}

package com.metagridrpt.savmoney.feature.accounts.di

import com.metagridrpt.savmoney.feature.accounts.AccountViewModel
import com.metagridrpt.savmoney.feature.accounts.beneficiary.AddEditBeneficiaryViewModel
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.AddEditSavingViewModel
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.details.SavingAccountDetailViewModel
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val AccountsModule = module {
    single<Json> { Json { ignoreUnknownKeys = true } }
    viewModelOf(::AccountViewModel)
    viewModelOf(::AddEditBeneficiaryViewModel)
    viewModelOf(::SavingAccountDetailViewModel)
    viewModelOf(::AddEditSavingViewModel)
}

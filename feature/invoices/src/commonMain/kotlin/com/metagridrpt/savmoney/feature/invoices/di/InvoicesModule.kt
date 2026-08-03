package com.metagridrpt.savmoney.feature.invoices.di

import com.metagridrpt.savmoney.feature.invoices.InvoicesViewModel
import com.metagridrpt.savmoney.feature.invoices.details.InvoiceDetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val InvoicesModule = module {
    viewModelOf(::InvoicesViewModel)
    viewModelOf(::InvoiceDetailViewModel)
}

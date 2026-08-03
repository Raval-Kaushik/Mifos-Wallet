package com.metagridrpt.savmoney.feature.history.di

import com.metagridrpt.savmoney.feature.history.HistoryViewModel
import com.metagridrpt.savmoney.feature.history.detail.TransactionDetailViewModel
import com.metagridrpt.savmoney.feature.history.transactions.SpecificTransactionsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val HistoryModule = module {
    viewModelOf(::HistoryViewModel)
    viewModelOf(::SpecificTransactionsViewModel)
    viewModelOf(::TransactionDetailViewModel)
}

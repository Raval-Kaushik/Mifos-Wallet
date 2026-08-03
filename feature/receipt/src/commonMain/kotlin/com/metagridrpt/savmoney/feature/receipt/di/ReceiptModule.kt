package com.metagridrpt.savmoney.feature.receipt.di

import com.metagridrpt.savmoney.feature.receipt.ReceiptViewModel
import org.koin.dsl.module

val ReceiptModule = module {
    factory { (transactionId: String) ->
        ReceiptViewModel(
            runReportRepository = get(),
            transactionId = transactionId,
        )
    }
}

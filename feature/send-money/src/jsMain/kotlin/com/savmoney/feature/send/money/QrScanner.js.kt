package com.savmoney.feature.send.money

import com.metagridrpt.savmoney.feature.send.money.QrScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.core.module.Module
import org.koin.dsl.module

class QrScannerImpl : QrScanner {
    override fun startScanning(): Flow<String?> {
        println("Not yet implemented")
        return emptyFlow()
    }
}

actual val ScannerModule: Module
    get() = module { single<QrScanner> { QrScannerImpl() } }

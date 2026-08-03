package com.metagridrpt.savmoney.feature.send.money

import co.touchlab.kermit.Logger
import com.google.android.gms.common.moduleinstall.ModuleInstallClient
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner
import com.metagridrpt.savmoney.feature.send.money.QrScanner
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import org.koin.core.module.Module

class QrScannerImp(
    private val scanner: GmsBarcodeScanner,
    private val playModule: ModuleInstallClient,
) : QrScanner {
    init {
        playModule
            .areModulesAvailable(scanner)
            .addOnSuccessListener {
                if (!it.areModulesAvailable()) {
                    val newRequest = ModuleInstallRequest.newBuilder().addApi(scanner).build()
                    playModule.installModules(newRequest)
                }
            }.addOnFailureListener {
                Logger.d("Failed to install QRCodeScanner Module")
            }
    }

    override fun startScanning(): Flow<String?> {
        return callbackFlow {
            scanner.startScan()
                .addOnSuccessListener {
                    launch {
                        send(it.rawValue)
                    }
                }.addOnFailureListener {
                    launch {
                        send(null)
                    }
                }
            awaitClose { }
        }
    }
}

actual val ScannerModule: Module
    get() = PlayScannerModule

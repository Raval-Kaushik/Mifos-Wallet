package com.metagridrpt.savmoney.feature.qr

import androidx.lifecycle.ViewModel
import com.metagridrpt.savmoney.core.data.util.UpiQrCodeProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update

class ScanQrViewModel : ViewModel() {

    private val _eventFlow = MutableStateFlow<ScanQrEvent?>(null)
    val eventFlow = _eventFlow.asSharedFlow()

    fun onScanned(data: String): Boolean {
        return try {
            UpiQrCodeProcessor.decodeUpiString(data)

            _eventFlow.update {
                ScanQrEvent.OnNavigateToSendScreen(data)
            }

            true
        } catch (e: Exception) {
            _eventFlow.update {
                ScanQrEvent.ShowToast("Scan a Valid Payment QR Code")
            }
            false
        }
    }
}

sealed interface ScanQrEvent {
    data class OnNavigateToSendScreen(val data: String) : ScanQrEvent
    data class ShowToast(val message: String) : ScanQrEvent
}

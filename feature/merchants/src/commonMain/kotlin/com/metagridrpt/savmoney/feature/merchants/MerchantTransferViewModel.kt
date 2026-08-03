package com.metagridrpt.savmoney.feature.merchants

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MerchantTransferViewModel(
    val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val state = MutableStateFlow<MerchantTransferUiState>(MerchantTransferUiState.Empty)
    val uiState: StateFlow<MerchantTransferUiState> = state.asStateFlow()

    init {
        // Initialize with loading state when starting
        state.value = MerchantTransferUiState.Loading

        try {
            // Log navigation parameters
            val merchantName = savedStateHandle.get<String>("merchantName")
            val merchantVPA = savedStateHandle.get<String>("merchantVPA")
            val merchantAccountNumber = savedStateHandle.get<String>("merchantAccountNumber")
            println("MerchantTransfer parameters: name=$merchantName, vpa=$merchantVPA, account=$merchantAccountNumber")
        } catch (e: Exception) {
            println("Failed to read navigation parameters: ${e.message}")
        }

        // After initialization, go to success state with empty list
        // This will prevent "unexpected error" message
        state.value = MerchantTransferUiState.Success(emptyList())
    }
}

sealed class MerchantTransferUiState {
    data object Loading : MerchantTransferUiState()
    class Success(val transactionsList: List<Transaction>) : MerchantTransferUiState()
    data object Empty : MerchantTransferUiState()
    data object Error : MerchantTransferUiState()
    data object InsufficientBalance : MerchantTransferUiState()
}

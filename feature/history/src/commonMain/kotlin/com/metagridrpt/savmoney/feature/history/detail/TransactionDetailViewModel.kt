package com.metagridrpt.savmoney.feature.history.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.AccountRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.TransferDetail
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.history.detail.TransactionDetailAction.TransferDetailReceive
import com.metagridrpt.savmoney.feature.history.detail.TransactionDetailState.ViewState.Content
import com.metagridrpt.savmoney.feature.history.detail.TransactionDetailState.ViewState.Error
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

internal class TransactionDetailViewModel(
    savedStateHandle: SavedStateHandle,
    accountRepository: AccountRepository,
) : BaseViewModel<TransactionDetailState, TransactionDetailEvent, TransactionDetailAction>(
    initialState = TransactionDetailState(TransactionDetailState.ViewState.Loading),
) {

    init {
        savedStateHandle.get<Long>("transferId")?.let { transferId ->
            accountRepository.getAccountTransfer(transferId).onEach {
                sendAction(TransferDetailReceive(it))
            }.launchIn(viewModelScope)
        }
    }

    override fun handleAction(action: TransactionDetailAction) {
        when (action) {
            is TransactionDetailAction.NavigateBack -> {
                sendEvent(TransactionDetailEvent.OnNavigateBack)
            }

            TransactionDetailAction.ShareTransaction -> {
                sendEvent(TransactionDetailEvent.OnShareTransaction)
            }

            TransactionDetailAction.ViewReceipt -> {
                val currentState = mutableStateFlow.value.viewState
                if (currentState is Content) {
                    sendEvent(TransactionDetailEvent.OnViewReceipt(currentState.transaction.id.toString()))
                }
            }

            is TransferDetailReceive -> handleTransferDetailReceive(action)
        }
    }

    private fun handleTransferDetailReceive(action: TransferDetailReceive) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(viewState = Error(action.result.exception.message ?: "Error"))
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = TransactionDetailState.ViewState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(viewState = Content(action.result.data))
                }
            }
        }
    }
}

internal data class TransactionDetailState(
    val viewState: ViewState,
) {
    internal sealed interface ViewState {
        data object Loading : ViewState
        data class Error(val message: String) : ViewState
        data class Content(val transaction: TransferDetail) : ViewState
    }
}

internal sealed interface TransactionDetailEvent {
    data object OnNavigateBack : TransactionDetailEvent
    data object OnShareTransaction : TransactionDetailEvent
    data class OnViewReceipt(val transactionId: String) : TransactionDetailEvent
}

internal sealed interface TransactionDetailAction {
    data object NavigateBack : TransactionDetailAction
    data object ShareTransaction : TransactionDetailAction
    data object ViewReceipt : TransactionDetailAction
    data class TransferDetailReceive(val result: DataState<TransferDetail>) :
        TransactionDetailAction
}

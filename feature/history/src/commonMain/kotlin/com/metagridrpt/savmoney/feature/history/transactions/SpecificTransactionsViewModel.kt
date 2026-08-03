package com.metagridrpt.savmoney.feature.history.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.AccountRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.TransferDetail
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.history.transactions.STState.ViewState.Content
import com.metagridrpt.savmoney.feature.history.transactions.STState.ViewState.Error
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

internal class SpecificTransactionsViewModel(
    private val accountRepository: AccountRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<STState, STEvent, STAction>(
    initialState = STState(viewState = STState.ViewState.Loading),
) {

    init {
        savedStateHandle.get<Long>("accountId")?.let { accountId ->
            savedStateHandle.get<Long>("transactionId")?.let { transactionId ->
                accountRepository.getTransaction(accountId, transactionId).onEach {
                    sendAction(STAction.Internal.TransactionReceive(it))
                }.launchIn(viewModelScope)
            }
        }
    }

    override fun handleAction(action: STAction) {
        when (action) {
            is STAction.NavigateBack -> {
                sendEvent(STEvent.OnNavigateBack)
            }

            is STAction.ViewTransaction -> {
                sendEvent(STEvent.OnViewTransaction(action.transferId))
            }

            is STAction.Internal.TransactionReceive -> handleTransactionReceive(action)
        }
    }

    private fun handleTransactionReceive(action: STAction.Internal.TransactionReceive) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = STState.ViewState.Loading)
                }
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(viewState = Error(action.result.exception.message.toString()))
                }
            }

            is DataState.Success -> {
                handleTransferDetailReceive(action.result.data)
            }
        }
    }

    private fun handleTransferDetailReceive(transaction: Transaction) {
        transaction.transferId?.let { transferId ->
            accountRepository.getAccountTransfer(transferId)
                .onEach { result: DataState<TransferDetail> ->
                    when (result) {
                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(viewState = Error(result.exception.message.toString()))
                            }
                        }

                        is DataState.Loading -> {
                            mutableStateFlow.update {
                                it.copy(viewState = STState.ViewState.Loading)
                            }
                        }

                        is DataState.Success -> {
                            mutableStateFlow.update {
                                it.copy(viewState = Content(transaction, result.data))
                            }
                        }
                    }
                }.launchIn(viewModelScope)
        } ?: run {
            mutableStateFlow.update {
                it.copy(viewState = Content(transaction, null))
            }
        }
    }
}

internal data class STState(
    val viewState: ViewState,
) {
    sealed interface ViewState {
        data object Loading : ViewState
        data class Error(val message: String) : ViewState
        data class Content(
            val transaction: Transaction,
            val detail: TransferDetail?,
        ) : ViewState
    }
}

internal sealed interface STEvent {
    data object OnNavigateBack : STEvent
    data class OnViewTransaction(val transferId: Long) : STEvent
}

internal sealed interface STAction {
    data object NavigateBack : STAction
    data class ViewTransaction(val transferId: Long) : STAction

    sealed interface Internal : STAction {
        data class TransactionReceive(val result: DataState<Transaction>) : Internal
    }
}

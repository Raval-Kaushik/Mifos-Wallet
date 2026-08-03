package com.metagridrpt.savmoney.feature.history

import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.SelfServiceRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionType
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.history.HistoryAction.Internal.TransactionsLoaded
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class HistoryViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    repository: SelfServiceRepository,
) : BaseViewModel<HistoryState, HistoryEvent, HistoryAction>(
    initialState = run {
        val clientId = requireNotNull(preferencesRepository.clientId.value)
        HistoryState(
            clientId = clientId,
            viewState = HistoryState.ViewState.Loading,
            transactionType = TransactionType.OTHER,
        )
    },
) {
    init {
        repository.getAccountsTransactions(state.clientId).onEach {
            sendAction(TransactionsLoaded(it))
        }.launchIn(viewModelScope)
    }

    override fun handleAction(action: HistoryAction) {
        when (action) {
            is HistoryAction.SetFilter -> applyFilter(action.filter)

            is HistoryAction.ViewTransaction -> {
                sendEvent(HistoryEvent.OnTransactionDetail(action.transferId))
            }

            is TransactionsLoaded -> handleTransactionLoaded(action)
        }
    }

    private fun applyFilter(filter: TransactionType) {
        val filteredTransactions = state.transactions.filter {
            if (filter == TransactionType.OTHER) {
                true
            } else {
                it.transactionType == filter
            }
        }

        mutableStateFlow.update {
            it.copy(
                transactionType = filter,
                viewState = if (filteredTransactions.isEmpty()) {
                    HistoryState.ViewState.Empty
                } else {
                    HistoryState.ViewState.Content(filteredTransactions)
                },
            )
        }
    }

    private fun handleTransactionLoaded(action: TransactionsLoaded) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = HistoryState.ViewState.Loading)
                }
            }

            is DataState.Error -> {
                val message = action.result.exception.message.toString()
                mutableStateFlow.update {
                    it.copy(viewState = HistoryState.ViewState.Error(message))
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(
                        transactions = action.result.data,
                        viewState = if (action.result.data.isEmpty()) {
                            HistoryState.ViewState.Empty
                        } else {
                            HistoryState.ViewState.Content(action.result.data)
                        },
                    )
                }
            }
        }
    }
}

data class HistoryState(
    val clientId: Long,
    val viewState: ViewState,
    val transactionType: TransactionType,
    val transactions: List<Transaction> = emptyList(),
) {
    sealed interface ViewState {
        data object Loading : ViewState
        data object Empty : ViewState
        data class Error(val message: String) : ViewState
        data class Content(val list: List<Transaction>) : ViewState
    }
}

sealed interface HistoryEvent {
    data class OnTransactionDetail(val transferId: Long) : HistoryEvent
}

sealed interface HistoryAction {
    data class SetFilter(val filter: TransactionType) : HistoryAction
    data class ViewTransaction(val transferId: Long) : HistoryAction

    sealed interface Internal : HistoryAction {
        data class TransactionsLoaded(val result: DataState<List<Transaction>>) : Internal
    }
}

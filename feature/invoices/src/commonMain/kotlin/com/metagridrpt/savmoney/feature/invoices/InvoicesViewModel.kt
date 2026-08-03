package com.metagridrpt.savmoney.feature.invoices

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.InvoiceRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

private const val KEY_STATE = "InvoiceViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class InvoicesViewModel(
    invoiceRepository: InvoiceRepository,
    repository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<InvoiceState, InvoiceEvent, InvoiceAction>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(repository.clientId.value)

        InvoiceState(clientId = clientId)
    },
) {
//    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)
//    }

    val invoiceUiState = invoiceRepository.getInvoices(state.clientId).mapLatest { result ->
        when (result) {
            is DataState.Loading -> InvoicesUiState.Loading
            is DataState.Error -> InvoicesUiState.Error(result.exception.message.toString())
            is DataState.Success -> {
                if (result.data.isEmpty()) {
                    InvoicesUiState.Empty
                } else {
                    InvoicesUiState.InvoiceList(result.data)
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InvoicesUiState.Loading,
    )

    override fun handleAction(action: InvoiceAction) {
        when (action) {
            is InvoiceAction.InvoiceClicked -> {
                sendEvent(InvoiceEvent.NavigateToInvoiceDetail(action.invoiceId))
            }
        }
    }
}

sealed interface InvoicesUiState {
    data object Loading : InvoicesUiState
    data object Empty : InvoicesUiState
    data class Error(val message: String) : InvoicesUiState
    data class InvoiceList(val list: List<Invoice>) : InvoicesUiState
}

@Parcelize
data class InvoiceState(
    val clientId: Long,
) : Parcelable

sealed interface InvoiceAction {
    data class InvoiceClicked(val invoiceId: Long) : InvoiceAction
}

sealed interface InvoiceEvent {
    data class NavigateToInvoiceDetail(val invoiceId: Long) : InvoiceEvent
}

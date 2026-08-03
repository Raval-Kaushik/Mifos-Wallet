package com.metagridrpt.savmoney.feature.invoices.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.InvoiceRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.invoices.details.InvoiceDetailAction.Internal.InvoiceDetailResultReceived
import com.metagridrpt.savmoney.feature.invoices.details.InvoiceDetailState.ViewState.Content
import com.metagridrpt.savmoney.feature.invoices.details.InvoiceDetailState.ViewState.Error
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

private const val KEY_STATE = "invoice_detail_state"

internal class InvoiceDetailViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    repository: InvoiceRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<InvoiceDetailState, InvoiceDetailEvent, InvoiceDetailAction>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(preferencesRepository.clientId.value)
        val invoiceId = requireNotNull(savedStateHandle.get<Long>("invoiceId"))

        InvoiceDetailState(
            clientId = clientId,
            invoiceId = invoiceId,
            viewState = InvoiceDetailState.ViewState.Loading,
        )
    },
) {

    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)

        repository.getInvoice(state.clientId, state.invoiceId).onEach {
            sendAction(InvoiceDetailResultReceived(it))
        }.launchIn(viewModelScope)
    }

    override fun handleAction(action: InvoiceDetailAction) {
        when (action) {
            is InvoiceDetailAction.NavigateBack -> {
                sendEvent(InvoiceDetailEvent.OnNavigateBack)
            }

            is InvoiceDetailResultReceived -> handleInvoiceDetailResult(action)
        }
    }

    private fun handleInvoiceDetailResult(action: InvoiceDetailResultReceived) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = InvoiceDetailState.ViewState.Loading)
                }
            }

            is DataState.Error -> {
                val message = action.result.exception.message.toString()
                mutableStateFlow.update {
                    it.copy(viewState = Error(message))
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

@Parcelize
internal data class InvoiceDetailState(
    val clientId: Long,
    val invoiceId: Long,
    val viewState: ViewState,
) : Parcelable {
    sealed interface ViewState : Parcelable {
        @Parcelize
        data object Loading : ViewState

        @Parcelize
        data class Error(val message: String) : ViewState

        @Parcelize
        data class Content(val invoice: Invoice) : ViewState
    }
}

internal sealed interface InvoiceDetailEvent {
    data object OnNavigateBack : InvoiceDetailEvent
}

internal sealed interface InvoiceDetailAction {
    data object NavigateBack : InvoiceDetailAction

    sealed interface Internal : InvoiceDetailAction {
        data class InvoiceDetailResultReceived(val result: DataState<Invoice>) : Internal
    }
}

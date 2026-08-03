package com.metagridrpt.savmoney.feature.accounts.savingsaccount.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountDetail
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.details.SADAction.Internal.SavingAccountDetailResultReceived
import com.metagridrpt.savmoney.feature.accounts.savingsaccount.details.SADState.ViewState.Error
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

private const val KEY = "saving_account_detail"

internal class SavingAccountDetailViewModel(
    savedStateHandle: SavedStateHandle,
    repository: SavingsAccountRepository,
) : BaseViewModel<SADState, SADEvent, SADAction>(
    initialState = savedStateHandle[KEY] ?: SADState(
        accountId = requireNotNull(savedStateHandle["accountId"]),
        viewState = SADState.ViewState.Loading,
    ),
) {

    val showOnlyTransactions: Boolean = savedStateHandle["showOnlyTransactions"] ?: false

    init {
        repository.getAccountDetail(state.accountId).onEach {
            sendAction(SavingAccountDetailResultReceived(it))
        }.launchIn(viewModelScope)
    }

    override fun handleAction(action: SADAction) {
        when (action) {
            is SADAction.NavigateBack -> {
                sendEvent(SADEvent.NavigateBack)
            }

            is SADAction.ViewTransaction -> {
                sendEvent(SADEvent.OnViewTransaction(action.clientId, action.accountId))
            }

            is SavingAccountDetailResultReceived -> handleSavingAccountDetailResult(action)
        }
    }

    private fun handleSavingAccountDetailResult(action: SavingAccountDetailResultReceived) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = SADState.ViewState.Loading)
                }
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(viewState = Error(action.result.exception.message.toString()))
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(viewState = SADState.ViewState.Content(action.result.data))
                }
            }
        }
    }
}

@Parcelize
internal data class SADState(
    val accountId: Long,
    val viewState: ViewState,
) : Parcelable {
    sealed interface ViewState : Parcelable {
        @Parcelize
        data object Loading : ViewState

        @Parcelize
        data class Error(val message: String) : ViewState

        @Parcelize
        data class Content(val data: SavingAccountDetail) : ViewState
    }
}

internal sealed interface SADEvent {
    data class ShowToast(val message: String) : SADEvent
    data class OnViewTransaction(val clientId: Long, val accountId: Long) : SADEvent
    data object NavigateBack : SADEvent
}

internal sealed interface SADAction {
    data object NavigateBack : SADAction
    data class ViewTransaction(val clientId: Long, val accountId: Long) : SADAction

    sealed interface Internal : SADAction {
        data class SavingAccountDetailResultReceived(
            val result: DataState<SavingAccountDetail>,
        ) : Internal
    }
}

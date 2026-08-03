package com.metagridrpt.savmoney.feature.home

import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.SelfServiceRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.account.DefaultAccount
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TRANSACTION_LIMIT = 5

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    repository: SelfServiceRepository,
) : BaseViewModel<HomeState, HomeEvent, HomeAction>(
    initialState = run {
        val client = requireNotNull(preferencesRepository.client.value)
        val defaultAccount = preferencesRepository.defaultAccountId.value

        HomeState(
            client = client,
            defaultAccountId = defaultAccount,
        )
    },
) {
    val accountState = repository.getActiveAccountsWithTransactions(
        clientId = state.client.id,
        limit = TRANSACTION_LIMIT,
    ).mapLatest { result ->
        when (result) {
            is DataState.Error -> ViewState.Error("No accounts found")

            is DataState.Loading -> ViewState.Loading

            is DataState.Success -> {
                if (state.defaultAccountId == null && result.data.accounts.isNotEmpty()) {
                    val accountId = result.data.accounts.first().id
                    val accountNo = result.data.accounts.first().number

                    sendAction(HomeAction.MarkAsDefault(accountId, accountNo))
                }

                ViewState.Content(
                    accounts = result.data.accounts,
                    transactions = result.data.transactions,
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ViewState.Loading,
    )

    init {
        viewModelScope.launch {
            preferencesRepository.kycLevel.collect { level ->
                if (level < 3) {
                    updateState { it.copy(dialogState = HomeState.DialogState.KYCPending) }
                } else {
                    updateState { it.copy(dialogState = null) }
                }
            }
        }
    }

    override fun handleAction(action: HomeAction) {
        when (action) {
            is HomeAction.RequestClicked -> {
                val vpa = state.client.mobileNo.ifEmpty { state.client.externalId }
                sendEvent(HomeEvent.NavigateToRequestScreen(vpa))
            }

            is HomeAction.SendClicked -> {
                sendEvent(HomeEvent.NavigateToSendScreen)
            }

            is HomeAction.ClientDetailsClicked -> {
                sendEvent(HomeEvent.NavigateToClientDetailScreen)
            }

            is HomeAction.OnClickSeeAllTransactions -> {
                val accountId = state.defaultAccountId
                    ?: (accountState.value as? ViewState.Content)?.accounts?.firstOrNull()?.id
                if (accountId != null) {
                    sendEvent(HomeEvent.NavigateToTransactionScreen(accountId, fromSeeAll = true))
                } else {
                    sendEvent(HomeEvent.NavigateToTransactionScreen(fromSeeAll = true))
                }
            }

            is HomeAction.TransactionClicked -> {
                sendEvent(
                    HomeEvent.NavigateToTransactionDetail(
                        action.accountId,
                        action.transactionId,
                    ),
                )
            }

            is HomeAction.OnDismissDialog -> {
                updateState { it.copy(dialogState = null) }
            }

            is HomeAction.OnNavigateBack -> {
                sendEvent(HomeEvent.NavigateBack)
            }

            is HomeAction.AccountDetailsClicked -> {
                sendEvent(HomeEvent.NavigateToAccountDetail(action.accountId))
            }

            is HomeAction.MarkAsDefault -> {
                viewModelScope.launch {
                    val result = preferencesRepository.updateDefaultAccount(
                        DefaultAccount(
                            accountId = action.accountId,
                            accountNo = action.accountNo,
                        ),
                    )

                    when (result) {
                        is DataState.Loading -> {}
                        is DataState.Error -> {
                            sendEvent(HomeEvent.ShowToast("Error marking account as default"))
                        }

                        is DataState.Success -> {
                            mutableStateFlow.update {
                                it.copy(defaultAccountId = action.accountId)
                            }
                            sendEvent(HomeEvent.ShowToast("Account marked as default"))
                        }
                    }
                }
            }

            is HomeAction.OnGoToKYC -> {
                updateState { it.copy(dialogState = null) }
                sendEvent(HomeEvent.NavigateToKYC)
            }
        }
    }
}

@Parcelize
data class HomeState(
    val client: Client,
    val defaultAccountId: Long?,
    val dialogState: DialogState? = null,
) : Parcelable {

    @Parcelize
    sealed class DialogState : Parcelable {

        @Parcelize
        data object Loading : DialogState()

        @Parcelize
        data class Error(val message: String) : DialogState()

        @Parcelize
        object KYCPending : DialogState()
    }
}

sealed interface ViewState {
    data object Loading : ViewState

    data class Error(val message: String) : ViewState

    data class Content(
        val accounts: List<Account>,
        val transactions: List<Transaction>,
    ) : ViewState
}

sealed interface HomeEvent {
    data object NavigateBack : HomeEvent
    data object NavigateToSendScreen : HomeEvent
    data class NavigateToTransactionScreen(
        val accountId: Long? = null,
        val fromSeeAll: Boolean = false,
    ) : HomeEvent

    data object NavigateToClientDetailScreen : HomeEvent
    data class NavigateToRequestScreen(val vpa: String) : HomeEvent
    data class NavigateToTransactionDetail(val accountId: Long, val transactionId: Long) : HomeEvent
    data class NavigateToAccountDetail(val accountId: Long) : HomeEvent
    data object NavigateToKYC : HomeEvent

    data class ShowToast(val message: String) : HomeEvent
}

sealed interface HomeAction {
    data object RequestClicked : HomeAction
    data object SendClicked : HomeAction
    data object ClientDetailsClicked : HomeAction
    data object OnClickSeeAllTransactions : HomeAction
    data object OnDismissDialog : HomeAction
    data object OnNavigateBack : HomeAction

    data class MarkAsDefault(val accountId: Long, val accountNo: String) : HomeAction
    data class AccountDetailsClicked(val accountId: Long) : HomeAction
    data class TransactionClicked(val accountId: Long, val transactionId: Long) : HomeAction
    object OnGoToKYC : HomeAction
}

package com.metagridrpt.savmoney.feature.settings.disablereason

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.model.codes.CodeValue
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY = "disable_reason"

internal class DisableReasonViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: SavingsAccountRepository,
) : BaseViewModel<DisableReasonState, DisableReasonEvent, DisableReasonAction>(
    initialState = DisableReasonState(
        accountId = savedStateHandle.get<Long>("accountId") ?: 0L,
        codeId = savedStateHandle.get<Long>("codeId") ?: 0L,
        viewState = DisableReasonState.ViewState.Loading,
        selectedReasonId = null,
        isProcessing = false,
        dialogState = null,
    ),
) {

    init {
        loadReasons()
    }

    private fun loadReasons() {
        viewModelScope.launch {
            repository.getCodeValues(mutableStateFlow.value.codeId)
                .onStart {
                    mutableStateFlow.update { it.copy(viewState = DisableReasonState.ViewState.Loading) }
                }
                .catch { e ->
                    mutableStateFlow.update {
                        it.copy(
                            viewState = DisableReasonState.ViewState.Error(
                                e.message ?: "Failed to load reasons",
                            ),
                        )
                    }
                }
                .collect { result ->
                    when (result) {
                        is DataState.Success -> {
                            val reasonsList = result.data
                                .filter { it.active == true }
                                .sortedBy { it.position }
                            if (reasonsList.isEmpty()) {
                                mutableStateFlow.update {
                                    it.copy(
                                        viewState = DisableReasonState.ViewState.Error("No disable reasons available"),
                                    )
                                }
                            } else {
                                mutableStateFlow.update {
                                    it.copy(
                                        viewState = DisableReasonState.ViewState.Content(reasonsList),
                                    )
                                }
                            }
                        }

                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(
                                    viewState = DisableReasonState.ViewState.Error(
                                        result.exception.message ?: "Failed to load reasons",
                                    ),
                                )
                            }
                        }

                        is DataState.Loading -> {
                            // Optionally update isProcessing or loading indicator
                        }
                    }
                }
        }
    }

    override fun handleAction(action: DisableReasonAction) {
        when (action) {
            is DisableReasonAction.NavigateBack -> {
                sendEvent(DisableReasonEvent.NavigateBack)
            }

            is DisableReasonAction.SelectReason -> {
                mutableStateFlow.update {
                    it.copy(selectedReasonId = action.reasonId)
                }
            }

            is DisableReasonAction.DisableAccount -> {
                showDisableConfirmationDialog()
            }

            is DisableReasonAction.ConfirmDisableAccount -> {
                disableAccount()
            }

            is DisableReasonAction.DismissDialog -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }
        }
    }

    private fun showDisableConfirmationDialog() {
        val selectedId = mutableStateFlow.value.selectedReasonId

        if (selectedId == null) {
            sendEvent(DisableReasonEvent.ShowToast("Please select a reason to disable the account"))
            return
        }

        mutableStateFlow.update {
            it.copy(
                dialogState = DisableReasonState.DialogState.Confirmation(
                    onConfirm = {
                        trySendAction(DisableReasonAction.DismissDialog)
                        trySendAction(DisableReasonAction.ConfirmDisableAccount)
                    },
                    onDismiss = {
                        trySendAction(DisableReasonAction.DismissDialog)
                    },
                ),
            )
        }
    }

    private fun disableAccount() {
        val selectedId = mutableStateFlow.value.selectedReasonId

        if (selectedId == null) {
            sendEvent(DisableReasonEvent.ShowToast("Please select a reason to disable the account"))
            return
        }

        mutableStateFlow.update {
            it.copy(isProcessing = true)
        }

        viewModelScope.launch {
            try {
                val result = repository.blockAccount(
                    accountId = mutableStateFlow.value.accountId,
                    reasonId = selectedId,
                )
                when (result) {
                    is DataState.Error -> {
                        mutableStateFlow.update {
                            it.copy(isProcessing = false)
                        }
                        sendEvent(DisableReasonEvent.ShowToast(result.exception.message.toString()))
                    }

                    is DataState.Success -> {
                        mutableStateFlow.update {
                            it.copy(isProcessing = false)
                        }
                        sendEvent(DisableReasonEvent.DisableSuccess)
                    }

                    else -> {
                        mutableStateFlow.update {
                            it.copy(isProcessing = false)
                        }
                    }
                }
            } catch (e: Exception) {
                mutableStateFlow.update {
                    it.copy(isProcessing = false)
                }
                sendEvent(DisableReasonEvent.ShowToast(e.message.toString()))
            }
        }
    }
}

sealed class DisableReasonEvent {
    /** Navigate back to previous screen */
    object NavigateBack : DisableReasonEvent()

    /** Show a toast message to user */
    data class ShowToast(val message: String) : DisableReasonEvent()

    /** Account has been successfully disabled */
    object DisableSuccess : DisableReasonEvent()
}

/**
 * Actions sent from UI to the ViewModel
 */
sealed class DisableReasonAction {
    /** Navigate back to previous screen */
    object NavigateBack : DisableReasonAction()

    /** User selects a reason for disabling account */
    data class SelectReason(val reasonId: Long) : DisableReasonAction()

    /** User initiates disabling of account */
    object DisableAccount : DisableReasonAction()

    /** User confirms disabling account in dialog */
    object ConfirmDisableAccount : DisableReasonAction()

    /** User dismisses a dialog */
    object DismissDialog : DisableReasonAction()
}

data class DisableReasonState(
    val viewState: ViewState = ViewState.Loading,
    val selectedReasonId: Long? = null,
    val isProcessing: Boolean = false,
    // default id, should be provided
    val codeId: Long = 0L,
    // account id for blocking the account
    val accountId: Long = 0L,
    val dialogState: DialogState? = null,
) {
    sealed class ViewState {
        object Loading : ViewState()
        data class Error(val message: String) : ViewState()
        data class Content(val reasons: List<CodeValue>) : ViewState()
    }

    sealed class DialogState {
        data class Confirmation(
            val onConfirm: () -> Unit,
            val onDismiss: () -> Unit,
        ) : DialogState()
    }
}

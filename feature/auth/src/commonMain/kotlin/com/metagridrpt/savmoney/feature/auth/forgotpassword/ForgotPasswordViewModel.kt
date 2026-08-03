package com.metagridrpt.savmoney.feature.auth.forgotpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_STATE = "forgot_password_state"
private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$")

class ForgotPasswordViewModel(
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<ForgotPasswordState, ForgotPasswordEvent, ForgotPasswordAction>(
    initialState = savedStateHandle[KEY_STATE] ?: ForgotPasswordState(),
) {
    override fun handleAction(action: ForgotPasswordAction) {
        when (action) {
            is ForgotPasswordAction.EmailChanged -> {
                mutableStateFlow.update {
                    it.copy(email = action.email)
                }
            }

            is ForgotPasswordAction.SendOtpClicked -> {
                if (isEmailValid(state.email)) {
                    sendOtp(state.email)
                } else {
                    mutableStateFlow.update {
                        it.copy(
                            dialogState = ForgotPasswordState.DialogState.Error(
                                "Please enter a valid email address",
                            ),
                        )
                    }
                }
            }

            is ForgotPasswordAction.BackButtonClicked -> {
                sendEvent(ForgotPasswordEvent.NavigateBack)
            }

            is ForgotPasswordAction.ErrorDialogDismiss -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
            }

            is ForgotPasswordAction.Internal.ReceiveOtpSendResult -> {
                handleOtpSendResult(action)
            }
        }
    }

    private fun isEmailValid(email: String): Boolean {
        return EMAIL_REGEX.matches(email)
    }

    private fun sendOtp(email: String) {
        mutableStateFlow.update {
            it.copy(dialogState = ForgotPasswordState.DialogState.Loading)
        }

        viewModelScope.launch {
            // Simulate API call to send OTP
            // In a real app, you would call a repository method here
            kotlinx.coroutines.delay(1000)

            // For now, mock a success result
            sendAction(ForgotPasswordAction.Internal.ReceiveOtpSendResult(DataState.Success(Unit)))
        }
    }

    private fun handleOtpSendResult(action: ForgotPasswordAction.Internal.ReceiveOtpSendResult) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ForgotPasswordState.DialogState.Error(
                            action.result.exception.message ?: "Failed to send OTP",
                        ),
                    )
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = ForgotPasswordState.DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
                sendEvent(ForgotPasswordEvent.ShowToast("OTP sent successfully"))
                sendEvent(ForgotPasswordEvent.NavigateToOtpVerification(state.email))
            }
        }
    }
}

@Parcelize
data class ForgotPasswordState(
    val email: String = "",
    val dialogState: DialogState? = null,
) : Parcelable {
    val isEmailValid: Boolean
        get() = EMAIL_REGEX.matches(email)

    sealed class DialogState : Parcelable {
        @Parcelize
        data class Error(val message: String) : DialogState()

        @Parcelize
        data object Loading : DialogState()
    }
}

sealed class ForgotPasswordEvent {
    data object NavigateBack : ForgotPasswordEvent()
    data class NavigateToOtpVerification(val email: String) : ForgotPasswordEvent()
    data class ShowToast(val message: String) : ForgotPasswordEvent()
}

sealed class ForgotPasswordAction {
    data class EmailChanged(val email: String) : ForgotPasswordAction()
    data object SendOtpClicked : ForgotPasswordAction()
    data object BackButtonClicked : ForgotPasswordAction()
    data object ErrorDialogDismiss : ForgotPasswordAction()

    sealed class Internal : ForgotPasswordAction() {
        data class ReceiveOtpSendResult(val result: DataState<Unit>) : Internal()
    }
}

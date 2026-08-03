package com.metagridrpt.savmoney.feature.auth.forgotpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_STATE = "forgot_password_otp_state"

class ForgotPasswordOtpViewModel(
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<ForgotPasswordOtpState, ForgotPasswordOtpEvent, ForgotPasswordOtpAction>(
    initialState = savedStateHandle[KEY_STATE] ?: ForgotPasswordOtpState(),
) {
    fun setEmail(email: String) {
        if (state.email.isEmpty()) {
            mutableStateFlow.update {
                it.copy(email = email)
            }
        }
    }

    override fun handleAction(action: ForgotPasswordOtpAction) {
        when (action) {
            is ForgotPasswordOtpAction.OtpChanged -> {
                // Only allow numeric characters
                val filteredOtp = action.otp.filter { it.isDigit() }

                // Limit to 6 digits
                val limitedOtp = filteredOtp.take(6)

                mutableStateFlow.update {
                    it.copy(otp = limitedOtp)
                }
            }

            is ForgotPasswordOtpAction.VerifyOtpClicked -> {
                if (state.otp.length == 6) {
                    verifyOtp(state.otp, state.email)
                } else {
                    mutableStateFlow.update {
                        it.copy(
                            dialogState = ForgotPasswordOtpState.DialogState.Error(
                                "Please enter a valid 6-digit OTP",
                            ),
                        )
                    }
                }
            }

            is ForgotPasswordOtpAction.ResendOtpClicked -> {
                resendOtp(state.email)
            }

            is ForgotPasswordOtpAction.BackButtonClicked -> {
                sendEvent(ForgotPasswordOtpEvent.NavigateBack)
            }

            is ForgotPasswordOtpAction.ErrorDialogDismiss -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
            }

            is ForgotPasswordOtpAction.Internal.ReceiveOtpVerifyResult -> {
                handleOtpVerifyResult(action)
            }

            is ForgotPasswordOtpAction.Internal.ReceiveOtpResendResult -> {
                handleOtpResendResult(action)
            }
        }
    }

    private fun verifyOtp(otp: String, email: String) {
        mutableStateFlow.update {
            it.copy(dialogState = ForgotPasswordOtpState.DialogState.Loading)
        }

        viewModelScope.launch {
            // Simulate API call to verify OTP
            // In a real app, you would call a repository method here
            kotlinx.coroutines.delay(1000)

            // For demo purposes, let's assume the OTP "123456" is valid
            if (otp == "123456") {
                sendAction(
                    ForgotPasswordOtpAction.Internal.ReceiveOtpVerifyResult(
                        DataState.Success(
                            email,
                        ),
                    ),
                )
            } else {
                sendAction(
                    ForgotPasswordOtpAction.Internal.ReceiveOtpVerifyResult(
                        DataState.Error(Exception("Invalid OTP. Please try again.")),
                    ),
                )
            }
        }
    }

    private fun resendOtp(email: String) {
        mutableStateFlow.update {
            it.copy(dialogState = ForgotPasswordOtpState.DialogState.Loading)
        }

        viewModelScope.launch {
            // Simulate API call to resend OTP
            kotlinx.coroutines.delay(1000)

            // For demo, always assume success
            sendAction(
                ForgotPasswordOtpAction.Internal.ReceiveOtpResendResult(
                    DataState.Success(
                        Unit,
                    ),
                ),
            )
        }
    }

    private fun handleOtpVerifyResult(action: ForgotPasswordOtpAction.Internal.ReceiveOtpVerifyResult) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ForgotPasswordOtpState.DialogState.Error(
                            action.result.exception.message ?: "Failed to verify OTP",
                        ),
                    )
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = ForgotPasswordOtpState.DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
                sendEvent(ForgotPasswordOtpEvent.ShowToast("OTP verified successfully"))
                sendEvent(ForgotPasswordOtpEvent.NavigateToResetPassword(action.result.data))
            }
        }
    }

    private fun handleOtpResendResult(action: ForgotPasswordOtpAction.Internal.ReceiveOtpResendResult) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ForgotPasswordOtpState.DialogState.Error(
                            action.result.exception.message ?: "Failed to resend OTP",
                        ),
                    )
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = ForgotPasswordOtpState.DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null, otp = "")
                }
                sendEvent(ForgotPasswordOtpEvent.ShowToast("OTP resent successfully"))
            }
        }
    }
}

@Parcelize
data class ForgotPasswordOtpState(
    val email: String = "",
    val otp: String = "",
    val dialogState: DialogState? = null,
) : Parcelable {
    sealed class DialogState : Parcelable {
        @Parcelize
        data class Error(val message: String) : DialogState()

        @Parcelize
        data object Loading : DialogState()
    }
}

sealed class ForgotPasswordOtpEvent {
    data object NavigateBack : ForgotPasswordOtpEvent()
    data class NavigateToResetPassword(val email: String) : ForgotPasswordOtpEvent()
    data class ShowToast(val message: String) : ForgotPasswordOtpEvent()
}

sealed class ForgotPasswordOtpAction {
    data class OtpChanged(val otp: String) : ForgotPasswordOtpAction()
    data object VerifyOtpClicked : ForgotPasswordOtpAction()
    data object ResendOtpClicked : ForgotPasswordOtpAction()
    data object BackButtonClicked : ForgotPasswordOtpAction()
    data object ErrorDialogDismiss : ForgotPasswordOtpAction()

    sealed class Internal : ForgotPasswordOtpAction() {
        data class ReceiveOtpVerifyResult(val result: DataState<String>) : Internal()
        data class ReceiveOtpResendResult(val result: DataState<Unit>) : Internal()
    }
}

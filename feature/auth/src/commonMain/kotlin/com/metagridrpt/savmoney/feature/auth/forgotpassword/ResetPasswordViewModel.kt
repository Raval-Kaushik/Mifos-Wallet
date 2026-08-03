package com.metagridrpt.savmoney.feature.auth.forgotpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_STATE = "reset_password_state"

class ResetPasswordViewModel(
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<ResetPasswordState, ResetPasswordEvent, ResetPasswordAction>(
    initialState = savedStateHandle[KEY_STATE] ?: ResetPasswordState(),
) {
    fun setEmail(email: String) {
        if (state.email.isEmpty()) {
            mutableStateFlow.update {
                it.copy(email = email)
            }
        }
    }

    override fun handleAction(action: ResetPasswordAction) {
        when (action) {
            is ResetPasswordAction.PasswordChanged -> {
                mutableStateFlow.update {
                    it.copy(
                        password = action.password,
                        passwordError = validatePasswordMatch(action.password, it.confirmPassword),
                    )
                }
            }

            is ResetPasswordAction.ConfirmPasswordChanged -> {
                mutableStateFlow.update {
                    it.copy(
                        confirmPassword = action.password,
                        passwordError = validatePasswordMatch(it.password, action.password),
                    )
                }
            }

            is ResetPasswordAction.TogglePasswordVisibility -> {
                mutableStateFlow.update {
                    it.copy(isPasswordVisible = !it.isPasswordVisible)
                }
            }

            is ResetPasswordAction.ToggleConfirmPasswordVisibility -> {
                mutableStateFlow.update {
                    it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible)
                }
            }

            is ResetPasswordAction.ResetPasswordClicked -> {
                if (state.password == state.confirmPassword) {
                    resetPassword(state.email, state.password)
                } else {
                    mutableStateFlow.update {
                        it.copy(
                            passwordError = "Passwords do not match",
                        )
                    }
                }
            }

            is ResetPasswordAction.BackButtonClicked -> {
                sendEvent(ResetPasswordEvent.NavigateBack)
            }

            is ResetPasswordAction.ErrorDialogDismiss -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
            }

            is ResetPasswordAction.Internal.ReceiveResetResult -> {
                handleResetResult(action)
            }
        }
    }

    private fun validatePasswordMatch(password: String, confirmPassword: String): String {
        return if (password.isNotEmpty() && confirmPassword.isNotEmpty() && password != confirmPassword) {
            "Passwords do not match"
        } else {
            ""
        }
    }

    private fun resetPassword(email: String, password: String) {
        mutableStateFlow.update {
            it.copy(dialogState = ResetPasswordState.DialogState.Loading)
        }

        viewModelScope.launch {
            // Simulate API call to reset password
            // In a real app, you would call a repository method here
            kotlinx.coroutines.delay(1000)

            // For demo purposes, always succeed
            sendAction(ResetPasswordAction.Internal.ReceiveResetResult(DataState.Success(email)))
        }
    }

    private fun handleResetResult(action: ResetPasswordAction.Internal.ReceiveResetResult) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ResetPasswordState.DialogState.Error(
                            action.result.exception.message ?: "Failed to reset password",
                        ),
                    )
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = ResetPasswordState.DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
                sendEvent(ResetPasswordEvent.ShowToast("Password reset successfully"))
                viewModelScope.launch {
                    kotlinx.coroutines.delay(1500) // 1.5 second delay
                    sendEvent(ResetPasswordEvent.NavigateToLogin(action.result.data))
                }
            }
        }
    }
}

@Parcelize
data class ResetPasswordState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val passwordError: String = "",
    val dialogState: DialogState? = null,
) : Parcelable {
    sealed class DialogState : Parcelable {
        @Parcelize
        data class Error(val message: String) : DialogState()

        @Parcelize
        data object Loading : DialogState()
    }
}

sealed class ResetPasswordEvent {
    data object NavigateBack : ResetPasswordEvent()
    data class NavigateToLogin(val email: String) : ResetPasswordEvent()
    data class ShowToast(val message: String) : ResetPasswordEvent()
}

sealed class ResetPasswordAction {
    data class PasswordChanged(val password: String) : ResetPasswordAction()
    data class ConfirmPasswordChanged(val password: String) : ResetPasswordAction()
    data object TogglePasswordVisibility : ResetPasswordAction()
    data object ToggleConfirmPasswordVisibility : ResetPasswordAction()
    data object ResetPasswordClicked : ResetPasswordAction()
    data object BackButtonClicked : ResetPasswordAction()
    data object ErrorDialogDismiss : ResetPasswordAction()

    sealed class Internal : ResetPasswordAction() {
        data class ReceiveResetResult(val result: DataState<String>) : Internal()
    }
}

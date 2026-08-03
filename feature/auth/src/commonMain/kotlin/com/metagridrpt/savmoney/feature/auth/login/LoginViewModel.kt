package com.metagridrpt.savmoney.feature.auth.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.domain.LoginUseCase
import com.metagridrpt.savmoney.core.model.user.UserInfo
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_STATE = "state"

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<LoginState, LoginEvent, LoginAction>(
    initialState = savedStateHandle[KEY_STATE] ?: LoginState(dialogState = null),
) {

    init {
        savedStateHandle.get<String>("username")?.let {
            trySendAction(LoginAction.UsernameChanged(it))
        }
    }

    override fun handleAction(action: LoginAction) {
        when (action) {
            is LoginAction.UsernameChanged -> {
                mutableStateFlow.update {
                    it.copy(username = action.username)
                }
            }

            is LoginAction.PasswordChanged -> {
                mutableStateFlow.update {
                    it.copy(password = action.password)
                }
            }

            is LoginAction.TogglePasswordVisibility -> {
                mutableStateFlow.update {
                    it.copy(isPasswordVisible = !it.isPasswordVisible)
                }
            }

            is LoginAction.LoginClicked -> {
                loginUser(state.username, state.password)
            }

            is LoginAction.Internal.ReceiveLoginResult -> {
                handleLoginResult(action)
            }

            is LoginAction.SignupClicked -> {
                sendEvent(LoginEvent.NavigateToSignup)
            }

            is LoginAction.ForgotPasswordClicked -> {
                sendEvent(LoginEvent.NavigateToForgotPassword)
            }

            is LoginAction.ErrorDialogDismiss -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
            }

            is LoginAction.PrivacyPolicyClicked -> {
                // Handle privacy policy click if needed
            }

            is LoginAction.PrivacyPolicyAcceptanceChanged -> {
                mutableStateFlow.update {
                    it.copy(isPrivacyPolicyAccepted = action.isAccepted)
                }
            }
        }
    }

    private fun handleLoginResult(action: LoginAction.Internal.ReceiveLoginResult) {
        when (action.loginResult) {
            is DataState.Error -> {
                val message = action.loginResult.exception.message ?: ""

                mutableStateFlow.update {
                    it.copy(dialogState = LoginState.DialogState.Error(message))
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = LoginState.DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
                sendEvent(LoginEvent.RegisterDevice(action.loginResult.data.clients.get(0)))
                sendEvent(LoginEvent.UpdateDeviceId(action.loginResult.data.userId.toString()))
                sendEvent(LoginEvent.NavigateToPasscodeScreen)
            }
        }
    }

    private fun loginUser(
        username: String,
        password: String,
    ) {
        // Only proceed if privacy policy is accepted
        if (!state.isPrivacyPolicyAccepted) {
            mutableStateFlow.update {
                it.copy(dialogState = LoginState.DialogState.Error("You must accept the Privacy Policy to continue"))
            }
            return
        }

        mutableStateFlow.update {
            it.copy(dialogState = LoginState.DialogState.Loading)
        }

        viewModelScope.launch {
            val result = loginUseCase(username, password)
            sendAction(LoginAction.Internal.ReceiveLoginResult(result))
        }
    }
}

@Parcelize
data class LoginState(
    val username: String = "",
    @IgnoredOnParcel
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val dialogState: DialogState?,
    val isPrivacyPolicyAccepted: Boolean = false,
) : Parcelable {
    sealed class DialogState : Parcelable {
        @Parcelize
        data class Error(val message: String) : DialogState()

        @Parcelize
        data object Loading : DialogState()
    }
}

sealed class LoginEvent {
    object NavigateBack : LoginEvent()
    object NavigateToSignup : LoginEvent()
    object NavigateToPasscodeScreen : LoginEvent()
    data class ShowToast(val message: String) : LoginEvent()
    object NavigateToForgotPassword : LoginEvent()
    data class RegisterDevice(val clientId: Long) : LoginEvent()
    data class UpdateDeviceId(val deviceId: String) : LoginEvent()
}

sealed class LoginAction {
    data class UsernameChanged(val username: String) : LoginAction()
    data class PasswordChanged(val password: String) : LoginAction()
    data object TogglePasswordVisibility : LoginAction()
    data object ErrorDialogDismiss : LoginAction()
    data object LoginClicked : LoginAction()
    data object SignupClicked : LoginAction()
    data object ForgotPasswordClicked : LoginAction()
    data object PrivacyPolicyClicked : LoginAction()
    data class PrivacyPolicyAcceptanceChanged(val isAccepted: Boolean) : LoginAction()

    sealed class Internal : LoginAction() {
        data class ReceiveLoginResult(
            val loginResult: DataState<UserInfo>,
        ) : Internal()
    }
}

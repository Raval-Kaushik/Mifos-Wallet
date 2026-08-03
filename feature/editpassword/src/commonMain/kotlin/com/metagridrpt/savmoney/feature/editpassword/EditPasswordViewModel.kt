package com.metagridrpt.savmoney.feature.editpassword

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.UserRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.ui.PasswordStrengthState
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.core.ui.utils.PasswordChecker
import com.metagridrpt.savmoney.core.ui.utils.PasswordStrength
import com.metagridrpt.savmoney.core.ui.utils.PasswordStrengthResult
import com.metagridrpt.savmoney.feature.editpassword.EditPasswordAction.Internal.ReceivePasswordStrengthResult
import com.metagridrpt.savmoney.feature.editpassword.EditPasswordAction.Internal.ReceiveUpdatePasswordResult
import com.metagridrpt.savmoney.feature.editpassword.EditPasswordDialog.Error
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_STATE = "state"
private const val MIN_PASSWORD_LENGTH = 8

internal class EditPasswordViewModel(
    private val userRepository: UserRepository,
    userPreferencesRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<EditPasswordState, EditPasswordEvent, EditPasswordAction>(
    initialState = savedStateHandle[KEY_STATE] ?: EditPasswordState(),
) {
    private val userInfo = userPreferencesRepository.userInfo.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null,
    )

    private var passwordStrengthJob: Job = Job().apply { complete() }

//    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)
//    }

    override fun handleAction(action: EditPasswordAction) {
        when (action) {
            is EditPasswordAction.CurrentPasswordChange -> {
                mutableStateFlow.update {
                    it.copy(currentPasswordInput = action.currentPassword)
                }
            }

            is EditPasswordAction.NewPasswordChange -> handleNewPasswordInput(action)

            is EditPasswordAction.ConfirmPasswordChange -> {
                mutableStateFlow.update {
                    it.copy(confirmPasswordInput = action.confirmPassword)
                }
            }

            EditPasswordAction.ErrorDialogDismiss -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }

            is ReceivePasswordStrengthResult -> handlePasswordStrengthResult(action)

            is ReceiveUpdatePasswordResult -> handleResult(action)

            EditPasswordAction.SubmitClick -> handleSubmitClick()

            is EditPasswordAction.NavigateBackClick -> {
                sendEvent(EditPasswordEvent.NavigateBack)
            }
        }
    }

    private fun handleNewPasswordInput(action: EditPasswordAction.NewPasswordChange) {
        // Update input:
        mutableStateFlow.update { it.copy(newPasswordInput = action.newPassword) }
        // Update password strength:
        passwordStrengthJob.cancel()
        if (action.newPassword.isEmpty()) {
            mutableStateFlow.update {
                it.copy(
                    passwordStrengthState = PasswordStrengthState.NONE,
                    passwordFeedback = emptyList(),
                )
            }
        } else {
            passwordStrengthJob = viewModelScope.launch {
                val result = PasswordChecker.getPasswordStrengthResult(action.newPassword)
                trySendAction(ReceivePasswordStrengthResult(result))
            }
        }
    }

    private fun handlePasswordStrengthResult(action: ReceivePasswordStrengthResult) {
        when (val result = action.result) {
            is PasswordStrengthResult.Success -> {
                val updatedState = when (result.passwordStrength) {
                    PasswordStrength.LEVEL_0 -> PasswordStrengthState.WEAK_1
                    PasswordStrength.LEVEL_1 -> PasswordStrengthState.WEAK_2
                    PasswordStrength.LEVEL_2 -> PasswordStrengthState.WEAK_3
                    PasswordStrength.LEVEL_3 -> PasswordStrengthState.GOOD
                    PasswordStrength.LEVEL_4 -> PasswordStrengthState.STRONG
                    PasswordStrength.LEVEL_5 -> PasswordStrengthState.VERY_STRONG
                }

                // Get password feedback regardless of strength level
                val feedback = PasswordChecker.getPasswordFeedback(state.newPasswordInput)

                mutableStateFlow.update { oldState ->
                    oldState.copy(
                        passwordStrengthState = updatedState,
                        passwordFeedback = feedback,
                    )
                }
            }

            is PasswordStrengthResult.Error -> {}
        }
    }

    private fun handleResult(action: ReceiveUpdatePasswordResult) {
        when (val result = action.result) {
            is DataState.Success -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
                sendEvent(EditPasswordEvent.ShowToast(result.data))
                sendEvent(EditPasswordEvent.OnLogoutUser)
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(dialogState = Error(result.exception.message.toString()))
                }
            }

            DataState.Loading -> {
                mutableStateFlow.update { it.copy(dialogState = EditPasswordDialog.Loading) }
            }
        }
    }

    private fun handleSubmitClick() = when {
        state.currentPasswordInput.isEmpty() -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("Please Enter Your Current Password"))
            }
        }

        state.isSamePassword -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("New password cannot be same as current password"))
            }
        }

        state.newPasswordInput.length < MIN_PASSWORD_LENGTH -> {
            mutableStateFlow.update {
                it.copy(
                    dialogState = Error(
                        "Password must be at least $MIN_PASSWORD_LENGTH characters long.",
                    ),
                )
            }
        }

        !state.isPasswordStrong || state.passwordFeedback.isNotEmpty() -> {
            val baseMessage = if (state.isPasswordStrong) {
                "Password could be stronger"
            } else {
                "Password is weak"
            }

            val feedbackMessage = if (state.passwordFeedback.isNotEmpty()) {
                "$baseMessage. " + state.passwordFeedback.joinToString(". ") + "."
            } else {
                "$baseMessage."
            }

            mutableStateFlow.update {
                it.copy(dialogState = Error(feedbackMessage))
            }
        }

        !state.isPasswordMatch -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("Passwords do not match."))
            }
        }

        else -> initiateUpdatePassword()
    }

    private fun initiateUpdatePassword() {
        mutableStateFlow.update {
            it.copy(dialogState = EditPasswordDialog.Loading)
        }

        updatePassword(state.currentPasswordInput, state.newPasswordInput)
    }

    private fun updatePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            val userId = requireNotNull(userInfo.value?.userId)
            val result = userRepository.updateUserPassword(userId, oldPassword, newPassword)

            sendAction(ReceiveUpdatePasswordResult(result))
        }
    }
}

@Parcelize
internal data class EditPasswordState(
    val currentPasswordInput: String = "",
    val newPasswordInput: String = "",
    val confirmPasswordInput: String = "",
    val dialogState: EditPasswordDialog? = null,
    val passwordStrengthState: PasswordStrengthState = PasswordStrengthState.NONE,
    val passwordFeedback: List<String> = emptyList(),
) : Parcelable {
    val isPasswordStrong: Boolean
        get() = when (passwordStrengthState) {
            PasswordStrengthState.NONE,
            PasswordStrengthState.WEAK_1,
            PasswordStrengthState.WEAK_2,
            PasswordStrengthState.WEAK_3,
            -> false

            PasswordStrengthState.GOOD,
            PasswordStrengthState.STRONG,
            PasswordStrengthState.VERY_STRONG,
            -> true
        }

    val isPasswordMatch: Boolean
        get() = newPasswordInput == confirmPasswordInput

    val isSamePassword: Boolean
        get() = currentPasswordInput == newPasswordInput
}

internal sealed interface EditPasswordDialog : Parcelable {
    @Parcelize
    data object Loading : EditPasswordDialog

    @Parcelize
    data class Error(val message: String) : EditPasswordDialog
}

internal sealed interface EditPasswordEvent {
    data object NavigateBack : EditPasswordEvent
    data object OnLogoutUser : EditPasswordEvent
    data class ShowToast(val message: String) : EditPasswordEvent
}

internal sealed interface EditPasswordAction {
    data class CurrentPasswordChange(val currentPassword: String) : EditPasswordAction
    data class NewPasswordChange(val newPassword: String) : EditPasswordAction
    data class ConfirmPasswordChange(val confirmPassword: String) : EditPasswordAction

    data object SubmitClick : EditPasswordAction
    data object NavigateBackClick : EditPasswordAction
    data object ErrorDialogDismiss : EditPasswordAction

    sealed class Internal : EditPasswordAction {
        data class ReceiveUpdatePasswordResult(
            val result: DataState<String>,
        ) : Internal()

        data class ReceivePasswordStrengthResult(
            val result: PasswordStrengthResult,
        ) : Internal()
    }
}

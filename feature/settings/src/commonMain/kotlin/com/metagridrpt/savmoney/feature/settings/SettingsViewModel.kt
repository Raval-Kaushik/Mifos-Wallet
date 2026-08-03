package com.metagridrpt.savmoney.feature.settings

import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.settings.SettingsAction.Internal.DisableAccountResult
import com.metagridrpt.savmoney.feature.settings.SettingsAction.NavigateToHelpAndSupport
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mobile_wallet.feature.settings.generated.resources.Res
import mobile_wallet.feature.settings.generated.resources.feature_settings_empty
import mobile_wallet.feature.settings.generated.resources.feature_settings_log_out_title
import mobile_wallet.feature.settings.generated.resources.feature_settings_support_contact
import org.jetbrains.compose.resources.StringResource

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val repository: SavingsAccountRepository,
) : BaseViewModel<SettingsState, SettingsEvent, SettingsAction>(
    initialState = run {
        val client = requireNotNull(userPreferencesRepository.client.value)

        SettingsState(
            client = client,
            dialogState = null,
        )
    },
) {

    override fun handleAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.NavigateBack -> {
                sendEvent(SettingsEvent.OnNavigateBack)
            }

            is SettingsAction.NavigateToFaqScreen -> {
                sendEvent(SettingsEvent.OnNavigateToFaqScreen)
            }

            is SettingsAction.ChangePasscode -> {
                sendEvent(SettingsEvent.OnNavigateToChangePasscodeScreen)
            }

            is SettingsAction.ChangePassword -> {
                sendEvent(SettingsEvent.OnNavigateToEditPasswordScreen)
            }

            is SettingsAction.NavigateToNotificationSettings -> {
                sendEvent(SettingsEvent.OnNavigateToNotificationSettings)
            }

            is SettingsAction.NavigateToHelpAndSupport -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = DialogState.HelpSupportBottomSheet(
                            supportNumberResource = Res.string.feature_settings_support_contact,
                            onCallClick = { number ->
                                trySendAction(SettingsAction.DismissDialog)
                                sendEvent(SettingsEvent.OnCallNumber(number))
                            },
                        ),
                    )
                }
            }

            is SettingsAction.DismissDialog -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }

            is SettingsAction.DisableAccount -> {
                sendEvent(
                    SettingsEvent.OnNavigateToDisableReasonScreen(
                        state.client.savingsAccountId,
                        35,
                    ),
                )
            }

            is SettingsAction.Logout -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = DialogState.Logout(
                            title = Res.string.feature_settings_log_out_title,
                            message = Res.string.feature_settings_empty,
                            onConfirm = {
                                trySendAction(SettingsAction.DismissDialog)
                                sendEvent(SettingsEvent.OnNavigateToLogout)
                            },
                        ),
                    )
                }
            }

            is SettingsAction.Internal.DisableAccount -> handleDisableAccount()

            is DisableAccountResult -> handleDisableAccountResult(action)

            is SettingsAction.ToggleBiometric -> {
                viewModelScope.launch {
                    userPreferencesRepository.setBiometricEnabled(action.enabled)
                    mutableStateFlow.update { it.copy(isBiometricEnabled = action.enabled) }
                }
            }
        }
    }

    private fun handleDisableAccount() {
        mutableStateFlow.update {
            it.copy(dialogState = DialogState.Loading)
        }

        // TODO:: this shouldn't work, we need account id to block account
        viewModelScope.launch {
            val result = repository.blockAccount(state.client.id)
            sendAction(DisableAccountResult(result))
        }
    }

    private fun handleDisableAccountResult(action: DisableAccountResult) {
        when (action.result) {
            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = DialogState.Error(
                            action.result.exception.message ?: "Error",
                        ),
                    )
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = DialogState.Loading)
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
                sendEvent(SettingsEvent.OnNavigateToLogout)
            }
        }
    }

    init {
        viewModelScope.launch {
            userPreferencesRepository.isBiometricEnabled.collect { enabled ->
                mutableStateFlow.update { it.copy(isBiometricEnabled = enabled) }
            }
        }
    }
}

data class SettingsState(
    val client: Client,
    val dialogState: DialogState? = null,
    val isBiometricEnabled: Boolean = false,
)

sealed interface DialogState {
    data object Loading : DialogState
    data class Error(val message: String) : DialogState
    data class DisableAccount(
        val title: StringResource,
        val message: StringResource,
        val onConfirm: () -> Unit,
    ) : DialogState

    data class Logout(
        val title: StringResource,
        val message: StringResource,
        val onConfirm: () -> Unit,
    ) : DialogState

    data class HelpSupportBottomSheet(
        val supportNumberResource: StringResource,
        val onCallClick: (String) -> Unit,
    ) : DialogState
}

sealed interface SettingsEvent {
    data object OnNavigateBack : SettingsEvent
    data object OnNavigateToEditPasswordScreen : SettingsEvent
    data object OnNavigateToChangePasscodeScreen : SettingsEvent
    data object OnNavigateToLogout : SettingsEvent
    data object OnNavigateToFaqScreen : SettingsEvent
    data object OnNavigateToNotificationSettings : SettingsEvent
    data object OnNavigateToHelpAndSupport : SettingsEvent
    data class OnNavigateToDisableReasonScreen(val accountId: Long, val codeId: Long) :
        SettingsEvent
    data class OnCallNumber(val phoneNumber: String) : SettingsEvent
}

sealed interface SettingsAction {
    data object NavigateBack : SettingsAction
    data object Logout : SettingsAction
    data object DisableAccount : SettingsAction
    data object ChangePasscode : SettingsAction
    data object ChangePassword : SettingsAction
    data object NavigateToFaqScreen : SettingsAction
    data object NavigateToNotificationSettings : SettingsAction
    data object NavigateToHelpAndSupport : SettingsAction
    data object DismissDialog : SettingsAction
    data class ToggleBiometric(val enabled: Boolean) : SettingsAction

    sealed interface Internal : SettingsAction {
        data object DisableAccount : Internal
        data class DisableAccountResult(val result: DataState<String>) : Internal
    }
}

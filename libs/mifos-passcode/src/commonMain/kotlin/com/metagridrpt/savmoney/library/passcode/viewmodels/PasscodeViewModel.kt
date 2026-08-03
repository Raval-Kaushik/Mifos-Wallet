package com.metagridrpt.savmoney.library.passcode.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.library.passcode.MODE_CHANGE
import com.metagridrpt.savmoney.library.passcode.MODE_PARAM
import com.metagridrpt.savmoney.library.passcode.utility.Step
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import proto.org.mifos.library.passcode.data.PasscodeManager

private const val KEY_STATE = "passcode_state"
private const val PASSCODE_LENGTH = 4
private const val ANIMATION_DELAY = 200L

class PasscodeViewModel(
    private val passcodeRepository: PasscodeManager,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<PasscodeState, PasscodeEvent, PasscodeAction>(
    initialState = savedStateHandle[KEY_STATE] ?: PasscodeState(
        mode = savedStateHandle.get<String>(MODE_PARAM) ?: "",
    ),
) {
    private var createPasscode = StringBuilder()
    private var confirmPasscode = StringBuilder()
    private var oldPasscode = StringBuilder()

    init {
        observePasscodeRepository()
    }

    private fun observePasscodeRepository() {
        viewModelScope.launch {
            passcodeRepository.hasPasscode.collect { hasPasscode ->
                mutableStateFlow.update {
                    it.copy(
                        hasPasscode = hasPasscode,
                        isPasscodeAlreadySet = hasPasscode && it.mode != MODE_CHANGE,
                    )
                }
            }
        }
    }

    override fun handleAction(action: PasscodeAction) {
        when (action) {
            is PasscodeAction.EnterKey -> enterKey(action.key)
            is PasscodeAction.DeleteKey -> deleteKey()
            is PasscodeAction.DeleteAllKeys -> deleteAllKeys()
            is PasscodeAction.TogglePasscodeVisibility -> togglePasscodeVisibility()
            is PasscodeAction.Restart -> restart()
            is PasscodeAction.Internal.ProcessCompletedPasscode -> processCompletedPasscode()
        }
    }

    private fun enterKey(key: String) {
        if (state.filledDots >= PASSCODE_LENGTH) return

        val currentPasscode = getCurrentBuffer()

        currentPasscode.append(key)

        mutableStateFlow.update {
            it.copy(
                currentPasscodeInput = currentPasscode.toString(),
                filledDots = currentPasscode.length,
            )
        }

        if (currentPasscode.length == PASSCODE_LENGTH) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(ANIMATION_DELAY)
                sendAction(PasscodeAction.Internal.ProcessCompletedPasscode)
            }
        }
    }

    private fun getCurrentBuffer(): StringBuilder {
        return when {
            state.mode == MODE_CHANGE && state.changeStep == ChangeStep.VerifyOld -> oldPasscode
            state.mode == MODE_CHANGE && state.changeStep == ChangeStep.EnterNew -> createPasscode
            state.mode == MODE_CHANGE && state.changeStep == ChangeStep.ConfirmNew -> confirmPasscode
            state.activeStep == Step.Create -> createPasscode
            else -> confirmPasscode
        }
    }

    private fun deleteKey() {
        val currentPasscode = getCurrentBuffer()
        if (currentPasscode.isNotEmpty()) {
            currentPasscode.deleteAt(currentPasscode.length - 1)
            mutableStateFlow.update {
                it.copy(
                    currentPasscodeInput = currentPasscode.toString(),
                    filledDots = currentPasscode.length,
                )
            }
        }
    }

    private fun deleteAllKeys() {
        val currentPasscode = getCurrentBuffer()
        currentPasscode.clear()
        mutableStateFlow.update {
            it.copy(
                currentPasscodeInput = "",
                filledDots = 0,
            )
        }
    }

    private fun togglePasscodeVisibility() {
        mutableStateFlow.update { it.copy(passcodeVisible = !it.passcodeVisible) }
    }

    private fun restart() {
        resetState()
    }

    private fun processCompletedPasscode() {
        viewModelScope.launch {
            when {
                state.mode == MODE_CHANGE && state.changeStep == ChangeStep.VerifyOld -> {
                    validateOldPasscode()
                }

                state.mode == MODE_CHANGE && state.changeStep == ChangeStep.EnterNew -> {
                    moveToConfirmChangeStep()
                }

                state.mode == MODE_CHANGE && state.changeStep == ChangeStep.ConfirmNew -> {
                    validateChangedPasscode()
                }
                state.isPasscodeAlreadySet -> validateExistingPasscode()
                state.activeStep == Step.Create -> moveToConfirmStep()
                else -> validateNewPasscode()
            }
        }
    }

    private suspend fun validateOldPasscode() {
        val savedPasscode = passcodeRepository.getPasscode.first()
        if (savedPasscode == oldPasscode.toString()) {
            // Move to enter new passcode step
            mutableStateFlow.update {
                it.copy(
                    changeStep = ChangeStep.EnterNew,
                    filledDots = 0,
                    currentPasscodeInput = "",
                )
            }
        } else {
            sendEvent(PasscodeEvent.PasscodeRejected)
            oldPasscode.clear()
            mutableStateFlow.update { it.copy(currentPasscodeInput = "", filledDots = 0) }
        }
    }

    private fun moveToConfirmChangeStep() {
        mutableStateFlow.update {
            it.copy(
                changeStep = ChangeStep.ConfirmNew,
                filledDots = 0,
                currentPasscodeInput = "",
            )
        }
    }

    private suspend fun validateChangedPasscode() {
        if (createPasscode.toString() == confirmPasscode.toString()) {
            passcodeRepository.savePasscode(confirmPasscode.toString())

            kotlinx.coroutines.delay(ANIMATION_DELAY)

            sendEvent(PasscodeEvent.PasscodeConfirmed(confirmPasscode.toString()))

            clearAllBuffers()
        } else {
            sendEvent(PasscodeEvent.PasscodeRejected)

            createPasscode.clear()
            confirmPasscode.clear()

            mutableStateFlow.update {
                it.copy(
                    changeStep = ChangeStep.EnterNew,
                    filledDots = 0,
                    currentPasscodeInput = "",
                )
            }
        }
    }

    private suspend fun validateExistingPasscode() {
        val savedPasscode = passcodeRepository.getPasscode.first()
        if (savedPasscode == createPasscode.toString()) {
            sendEvent(PasscodeEvent.PasscodeConfirmed(createPasscode.toString()))
            createPasscode.clear()
        } else {
            sendEvent(PasscodeEvent.PasscodeRejected)
        }
        mutableStateFlow.update { it.copy(currentPasscodeInput = "") }
    }

    private fun moveToConfirmStep() {
        mutableStateFlow.update {
            it.copy(
                activeStep = Step.Confirm,
                filledDots = 0,
                currentPasscodeInput = "",
            )
        }
    }

    private suspend fun validateNewPasscode() {
        if (createPasscode.toString() == confirmPasscode.toString()) {
            passcodeRepository.savePasscode(confirmPasscode.toString())
            sendEvent(PasscodeEvent.PasscodeConfirmed(confirmPasscode.toString()))
            resetState()
        } else {
            sendEvent(PasscodeEvent.PasscodeRejected)
            resetState()
        }
    }

    private fun resetState() {
        mutableStateFlow.update {
            PasscodeState(
                hasPasscode = it.hasPasscode,
                isPasscodeAlreadySet = it.isPasscodeAlreadySet,
                mode = it.mode,
                changeStep = if (it.mode == MODE_CHANGE) ChangeStep.VerifyOld else it.changeStep,
            )
        }
        clearAllBuffers()
    }

    private fun clearAllBuffers() {
        createPasscode.clear()
        confirmPasscode.clear()
        oldPasscode.clear()
    }
}

enum class ChangeStep {
    VerifyOld,
    EnterNew,
    ConfirmNew,
}

@Parcelize
data class PasscodeState(
    val hasPasscode: Boolean = false,
    val activeStep: Step = Step.Create,
    val filledDots: Int = 0,
    val passcodeVisible: Boolean = false,
    val currentPasscodeInput: String = "",
    val isPasscodeAlreadySet: Boolean = false,
    val mode: String = "",
    val changeStep: ChangeStep = ChangeStep.VerifyOld,
) : Parcelable

sealed class PasscodeEvent {
    data class PasscodeConfirmed(val passcode: String) : PasscodeEvent()
    data object PasscodeRejected : PasscodeEvent()
}

sealed class PasscodeAction {
    data class EnterKey(val key: String) : PasscodeAction()
    data object DeleteKey : PasscodeAction()
    data object DeleteAllKeys : PasscodeAction()
    data object TogglePasscodeVisibility : PasscodeAction()
    data object Restart : PasscodeAction()

    sealed class Internal : PasscodeAction() {
        data object ProcessCompletedPasscode : Internal()
    }
}

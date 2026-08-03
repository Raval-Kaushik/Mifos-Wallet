package com.metagridrpt.savmoney.feature.standing.instruction

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.StandingInstructionRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.standing.instruction.createOrUpdate.SIAddEditType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mobile_wallet.feature.standing_instruction.generated.resources.Res
import mobile_wallet.feature.standing_instruction.generated.resources.feature_standing_instruction_delete
import mobile_wallet.feature.standing_instruction.generated.resources.feature_standing_instruction_delete_message
import org.jetbrains.compose.resources.StringResource

private const val KEY_STATE = "standing_instruction_state"

class StandingInstructionViewModel(
    private val repository: UserPreferencesRepository,
    private val siRepository: StandingInstructionRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<SIUiState, SIEvent, SIAction>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(repository.clientId.value)

        SIUiState(clientId = clientId)
    },
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val viewState = siRepository.getAllStandingInstructions(state.clientId).mapLatest { result ->
        when (result) {
            is DataState.Loading -> SIViewState.Loading
            is DataState.Error -> SIViewState.Error(result.exception.message.toString())
            is DataState.Success -> {
                if (result.data.isEmpty()) {
                    SIViewState.Empty
                } else {
                    SIViewState.Content(result.data)
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SIViewState.Loading,
    )

//    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)
//    }

    override fun handleAction(action: SIAction) {
        when (action) {
            is SIAction.AddNewSI -> {
                sendEvent(SIEvent.OnAddEditSI(SIAddEditType.AddItem))
            }

            is SIAction.EditSIDetails -> {
                sendEvent(SIEvent.OnAddEditSI(SIAddEditType.EditItem(action.siId)))
            }

            is SIAction.ViewSIDetails -> {
                sendEvent(SIEvent.OnNavigateToSIDetails(action.siId))
            }

            is SIAction.DismissDialog -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }

            is SIAction.OnDeleteSI -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = SIUiState.DialogState.DeleteSI(
                            title = Res.string.feature_standing_instruction_delete,
                            message = Res.string.feature_standing_instruction_delete_message,
                            onConfirm = {
                                trySendAction(SIAction.Internal.DeleteSI(action.siId))
                            },
                        ),
                    )
                }
            }

            is SIAction.Internal.DeleteSI -> deleteSI(action)

            is SIAction.Internal.HandleSIDeleteResult -> handleDeleteResult(action)
        }
    }

    private fun deleteSI(action: SIAction.Internal.DeleteSI) {
        mutableStateFlow.update {
            it.copy(dialogState = SIUiState.DialogState.Loading)
        }

        viewModelScope.launch {
            val result = siRepository.deleteStandingInstruction(action.siId)

            sendAction(SIAction.Internal.HandleSIDeleteResult(result))
        }
    }

    private fun handleDeleteResult(action: SIAction.Internal.HandleSIDeleteResult) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = SIUiState.DialogState.Loading)
                }
            }

            is DataState.Error -> {
                val message = action.result.exception.message.toString()
                mutableStateFlow.update {
                    it.copy(dialogState = SIUiState.DialogState.Error(message))
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }

                sendEvent(SIEvent.ShowToast(action.result.data))
            }
        }
    }
}

@Parcelize
data class SIUiState(
    val clientId: Long,
    @IgnoredOnParcel
    val dialogState: DialogState? = null,
) : Parcelable {

    sealed interface DialogState {
        data object Loading : DialogState

        data class Error(val message: String) : DialogState

        data class DeleteSI(
            val title: StringResource,
            val message: StringResource,
            val onConfirm: () -> Unit,
        ) : DialogState
    }
}

sealed interface SIViewState {
    val hasFab: Boolean
    val isPullRefreshEnabled: Boolean

    data object Loading : SIViewState {
        override val hasFab: Boolean get() = false
        override val isPullRefreshEnabled: Boolean get() = false
    }

    data class Error(val message: String) : SIViewState {
        override val hasFab: Boolean get() = false
        override val isPullRefreshEnabled: Boolean get() = false
    }

    data object Empty : SIViewState {
        val title: String get() = "No Standing Instructions"
        val message: String get() = "No standing instructions found for this client."
        val btnText: String get() = "Add New SI"
        val btnIcon: ImageVector get() = MifosIcons.Add

        override val hasFab: Boolean get() = false
        override val isPullRefreshEnabled: Boolean get() = true
    }

    data class Content(val list: List<StandingInstruction>) : SIViewState {
        override val hasFab: Boolean get() = true
        override val isPullRefreshEnabled: Boolean get() = true
    }
}

sealed interface SIEvent {
    data class ShowToast(val message: String) : SIEvent
    data class OnNavigateToSIDetails(val siId: Long) : SIEvent
    data class OnAddEditSI(val type: SIAddEditType) : SIEvent
}

sealed interface SIAction {
    data object AddNewSI : SIAction
    data class OnDeleteSI(val siId: Long) : SIAction
    data class EditSIDetails(val siId: Long) : SIAction
    data class ViewSIDetails(val siId: Long) : SIAction

    data object DismissDialog : SIAction

    sealed interface Internal : SIAction {
        data class DeleteSI(val siId: Long) : Internal
        data class HandleSIDeleteResult(val result: DataState<String>) : Internal
    }
}

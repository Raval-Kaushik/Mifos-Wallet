package com.metagridrpt.savmoney.feature.standing.instruction.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.StandingInstructionRepository
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

private const val KEY_STATE = "sid_details_state"

internal class SIDetailViewModel(
    repository: StandingInstructionRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<SIDetailState, SIDEvent, SIDAction>(
    initialState = savedStateHandle[KEY_STATE] ?: SIDetailState(ViewState.Loading),
) {

    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)

        val instructionId = requireNotNull(savedStateHandle.get<Long>("instructionId"))

        repository.getStandingInstruction(instructionId).onEach {
            sendAction(SIDAction.Internal.HandleSIDResult(it))
        }.launchIn(viewModelScope)
    }

    override fun handleAction(action: SIDAction) {
        when (action) {
            is SIDAction.NavigateBack -> sendEvent(SIDEvent.OnNavigateBack)

            is SIDAction.Internal.HandleSIDResult -> handleSIDResult(action)
        }
    }

    private fun handleSIDResult(action: SIDAction.Internal.HandleSIDResult) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(viewState = ViewState.Loading)
                }
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(viewState = ViewState.Error(action.result.message))
                }
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(viewState = ViewState.Content(action.result.data))
                }
            }
        }
    }
}

@Parcelize
internal data class SIDetailState(
    val viewState: ViewState,
) : Parcelable

internal sealed interface ViewState : Parcelable {
    @Parcelize
    data object Loading : ViewState

    @Parcelize
    data class Error(val message: String) : ViewState

    @Parcelize
    data class Content(val data: StandingInstruction) : ViewState
}

internal sealed interface SIDEvent {
    data object OnNavigateBack : SIDEvent
}

internal sealed interface SIDAction {

    data object NavigateBack : SIDAction

    sealed interface Internal : SIDAction {
        data class HandleSIDResult(val result: DataState<StandingInstruction>) : SIDAction
    }
}

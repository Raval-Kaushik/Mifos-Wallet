package com.metagridrpt.savmoney.feature.savedcards.details

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.SavedCardRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.savedcards.SavedCard
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

private const val KEY_STATE = "card_detail_state"

internal class CardDetailViewModel(
    repository: SavedCardRepository,
    userRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<CardDetailState, CardDetailEvent, CardDetailAction>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(userRepository.clientId.value)
        val cardId = requireNotNull(savedStateHandle.get<Long>("cardId"))

        CardDetailState(
            clientId = clientId,
            cardId = cardId,
        )
    },
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val cartDetailState = repository.getSavedCard(state.clientId, state.cardId)
        .mapLatest { result ->
            when (result) {
                is DataState.Loading -> ViewState.Loading
                is DataState.Error -> ViewState.Error(result.exception.message.toString())
                is DataState.Success -> ViewState.Content(result.data)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ViewState.Loading,
        )

//    init {
//        stateFlow
//            .onEach { savedStateHandle[KEY_STATE] = it }
//            .launchIn(viewModelScope)
//    }

    override fun handleAction(action: CardDetailAction) {
        when (action) {
            CardDetailAction.NavigateBack -> {
                sendEvent(CardDetailEvent.OnNavigateBack)
            }
        }
    }
}

@Parcelize
internal data class CardDetailState(
    val clientId: Long,
    val cardId: Long,
) : Parcelable

internal sealed interface ViewState {
    data object Loading : ViewState

    data class Error(val message: String) : ViewState

    data class Content(val savedCard: SavedCard) : ViewState {
        val selectedColor = Color(savedCard.backgroundColor.toULong())
    }
}

internal sealed interface CardDetailEvent {
    data object OnNavigateBack : CardDetailEvent
}

internal sealed interface CardDetailAction {
    data object NavigateBack : CardDetailAction
}

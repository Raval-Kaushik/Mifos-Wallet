package com.metagridrpt.savmoney.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.user.UserInfo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import proto.org.mifos.library.passcode.data.PasscodeManager

class MifosPayViewModel(
    private val userDataRepository: UserPreferencesRepository,
    private val passcodeManager: PasscodeManager,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> = userDataRepository.userInfo.map {
        MainUiState.Success(it)
    }.stateIn(
        scope = viewModelScope,
        initialValue = MainUiState.Loading,
        started = SharingStarted.WhileSubscribed(5_000),
    )

    fun logOut() {
        viewModelScope.launch {
            userDataRepository.logOut()
            passcodeManager.clearPasscode()
        }
    }
}

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Success(val userData: UserInfo) : MainUiState
}

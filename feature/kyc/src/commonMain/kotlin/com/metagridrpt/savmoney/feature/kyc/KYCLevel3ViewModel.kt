package com.metagridrpt.savmoney.feature.kyc

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.DateHelper
import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.common.takeUntilResultSuccess
import com.metagridrpt.savmoney.core.data.repository.KycLevelRepository
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel1Details
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

private const val KEY_STATE = "kyc_level_3_state"

internal class KYCLevel3ViewModel(
    private val kycLevelRepository: KycLevelRepository,
    private val repository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<KycLevel3State, KycLevel3Event, KycLevel3Action>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(repository.clientId.value)
        KycLevel3State(clientId = clientId)
    },
) {

    init {
        kycLevelRepository.fetchKYCLevel1Details(state.clientId)
            .takeUntilResultSuccess()
            .onEach {
                sendAction(KycLevel3Action.Internal.HandleLevel3Result(it))
            }.launchIn(viewModelScope)
    }

    override fun handleAction(action: KycLevel3Action) {
        when (action) {
            is KycLevel3Action.FirstNameChanged -> {
                mutableStateFlow.update {
                    it.copy(firstNameInput = action.firstName)
                }
            }

            is KycLevel3Action.LastNameChanged -> {
                mutableStateFlow.update {
                    it.copy(lastNameInput = action.lastName)
                }
            }

            is KycLevel3Action.AddressLine1Changed -> {
                mutableStateFlow.update {
                    it.copy(addressLine1Input = action.addressLine1)
                }
            }

            is KycLevel3Action.AddressLine2Changed -> {
                mutableStateFlow.update {
                    it.copy(addressLine2Input = action.addressLine2)
                }
            }

            is KycLevel3Action.MobileNoChanged -> {
                mutableStateFlow.update {
                    it.copy(mobileNoInput = action.mobileNo)
                }
            }

            is KycLevel3Action.DobChanged -> {
                val formattedDate = DateHelper.getDateAsStringFromLong(action.dob)
                mutableStateFlow.update {
                    it.copy(dobInput = formattedDate)
                }
            }

            is KycLevel3Action.SubmitKycDetails -> handleSubmitKycDetails()
            is KycLevel3Action.Internal.HandleLevel3Result -> handleLevel3Result(action)
            is KycLevel3Action.Internal.KycLevel3DetailsResult -> handleKycLevel3DetailsResult(
                action,
            )
        }
    }

    private fun handleSubmitKycDetails() {
        viewModelScope.launch {
            mutableStateFlow.update { it.copy(dialogState = KycLevel3State.DialogState.Loading) }

            val result = kycLevelRepository.updateKYCLevel1Details(state.clientId, state.details)
            handleKycLevel3DetailsResult(KycLevel3Action.Internal.KycLevel3DetailsResult(result))
        }
    }

    private fun handleKycLevel3DetailsResult(action: KycLevel3Action.Internal.KycLevel3DetailsResult) {
        when (val result = action.result) {
            is DataState.Success -> {
                mutableStateFlow.update { it.copy(dialogState = null) }
                viewModelScope.launch {
                    sendEvent(KycLevel3Event.ShowToast("KYC details successfully submitted"))
                    kotlinx.coroutines.delay(2000)
                    sendEvent(KycLevel3Event.OnNavigateBack)
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = KycLevel3State.DialogState.Loading)
                }
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = KycLevel3State.DialogState.Error(
                            result.exception.message ?: "Failed to submit KYC details",
                        ),
                    )
                }
            }
        }
    }

    private fun handleLevel3Result(action: KycLevel3Action.Internal.HandleLevel3Result) {
        when (action.result) {
            is DataState.Success -> {
                action.result.data?.let { data ->
                    mutableStateFlow.update {
                        it.copy(
                            firstNameInput = data.firstName,
                            lastNameInput = data.lastName,
                            addressLine1Input = data.addressLine1,
                            addressLine2Input = data.addressLine2,
                            mobileNoInput = data.mobileNo,
                            dobInput = data.dob,
                            currentLevelInput = "KYC_LEVEL_3",
                            doesExist = true,
                            dialogState = null,
                        )
                    }
                } ?: run {
                    mutableStateFlow.update {
                        it.copy(dialogState = null)
                    }
                }
            }

            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = KycLevel3State.DialogState.Loading)
                }
            }

            else -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }
        }
    }
}

internal sealed interface KycLevel3Event {
    data object NavigateToKycLevel4 : KycLevel3Event
    data object OnNavigateBack : KycLevel3Event
    data class ShowToast(val message: String) : KycLevel3Event
}

internal sealed interface KycLevel3Action {
    data class FirstNameChanged(val firstName: String) : KycLevel3Action
    data class LastNameChanged(val lastName: String) : KycLevel3Action
    data class AddressLine1Changed(val addressLine1: String) : KycLevel3Action
    data class AddressLine2Changed(val addressLine2: String) : KycLevel3Action
    data class MobileNoChanged(val mobileNo: String) : KycLevel3Action
    data class DobChanged(val dob: Long) : KycLevel3Action
    data object SubmitKycDetails : KycLevel3Action

    sealed interface Internal : KycLevel3Action {
        data class HandleLevel3Result(val result: DataState<KYCLevel1Details?>) : Internal
        data class KycLevel3DetailsResult(val result: DataState<String>) : Internal
    }
}

@Parcelize
internal data class KycLevel3State(
    val clientId: Long,
    val firstNameInput: String = "",
    val lastNameInput: String = "",
    val addressLine1Input: String = "",
    val addressLine2Input: String = "",
    val mobileNoInput: String = "",
    val dobInput: String = "",
    val currentLevelInput: String = "KYC_LEVEL_3",
    val doesExist: Boolean = false,
    val dialogState: DialogState? = null,
) : Parcelable {
    @IgnoredOnParcel
    val title: String
        get() = if (doesExist) "Update Basic Details" else "Enter Basic Details"

    @IgnoredOnParcel
    val submitButtonText: String
        get() = if (doesExist) "Update" else "Submit"

    @IgnoredOnParcel
    val initialDate = Clock.System.now().toEpochMilliseconds()

    @IgnoredOnParcel
    val details = KYCLevel1Details(
        firstName = firstNameInput,
        lastName = lastNameInput,
        addressLine1 = addressLine1Input,
        addressLine2 = addressLine2Input,
        mobileNo = mobileNoInput,
        dob = dobInput,
        currentLevel = currentLevelInput,
    )

    sealed interface DialogState : Parcelable {
        @Parcelize
        data object Loading : DialogState

        @Parcelize
        data class Error(val message: String) : DialogState
    }
}

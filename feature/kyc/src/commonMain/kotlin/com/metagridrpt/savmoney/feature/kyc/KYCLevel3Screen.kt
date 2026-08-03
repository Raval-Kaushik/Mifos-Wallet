package com.metagridrpt.savmoney.feature.kyc

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metagridrpt.savmoney.core.designsystem.component.MifosButton
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import kotlinx.coroutines.launch
import mobile_wallet.feature.kyc.generated.resources.Res
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_address_line_1
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_address_line_2
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_first_name
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_last_name
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_phone_number
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_select_dob
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun KYCLevel3Screen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KYCLevel3ViewModel = koinViewModel(),
) {
    val uiState by viewModel.stateFlow.collectAsState()

    KYCLevel3ScreenContent(
        modifier = modifier,
        navigateBack = navigateBack,
        uiState = uiState,
    )
}

@Composable
private fun KYCLevel3ScreenContent(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    uiState: KycLevel3State,
) {
    val viewModel = koinViewModel<KYCLevel3ViewModel>()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is KycLevel3Event.ShowToast -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
                is KycLevel3Event.NavigateToKycLevel4 -> {
                }

                is KycLevel3Event.OnNavigateBack -> {
                    navigateBack()
                }
            }
        }
    }

    MifosScaffold(
        topBarTitle = "Review & Submit",
        backPress = navigateBack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            when {
                uiState.dialogState is KycLevel3State.DialogState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.dialogState is KycLevel3State.DialogState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (uiState.dialogState as KycLevel3State.DialogState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .padding(16.dp),
                        ) {
                            KYCLevel1Content(uiState)
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        MifosButton(
                            onClick = { viewModel.trySendAction(KycLevel3Action.SubmitKycDetails) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                        ) {
                            Text(text = "Submit KYC Details")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KYCLevel1Content(uiState: KycLevel3State) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_first_name),
            value = uiState.firstNameInput,
        )
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_last_name),
            value = uiState.lastNameInput,
        )
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_phone_number),
            value = uiState.mobileNoInput,
        )
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_address_line_1),
            value = uiState.addressLine1Input,
        )
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_address_line_2),
            value = uiState.addressLine2Input,
        )
        ReadOnlyField(
            label = stringResource(Res.string.feature_kyc_select_dob),
            value = uiState.dobInput,
        )
    }
}

@Composable
private fun ReadOnlyField(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier.padding(vertical = 4.dp),
        )
    }
}

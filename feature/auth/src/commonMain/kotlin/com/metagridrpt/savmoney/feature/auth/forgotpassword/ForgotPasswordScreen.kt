package com.metagridrpt.savmoney.feature.auth.forgotpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metagridrpt.savmoney.core.designsystem.component.BasicDialogState
import com.metagridrpt.savmoney.core.designsystem.component.LoadingDialogState
import com.metagridrpt.savmoney.core.designsystem.component.MifosBasicDialog
import com.metagridrpt.savmoney.core.designsystem.component.MifosButton
import com.metagridrpt.savmoney.core.designsystem.component.MifosLoadingDialog
import com.metagridrpt.savmoney.core.designsystem.component.MifosOutlinedTextField
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.component.MifosTopAppBar
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.designsystem.theme.MifosTheme
import com.metagridrpt.savmoney.core.designsystem.theme.grey
import com.metagridrpt.savmoney.core.designsystem.theme.styleNormal18sp
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit,
    navigateToOtpVerification: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = koinViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    EventsEffect(viewModel) { event ->
        when (event) {
            is ForgotPasswordEvent.NavigateBack -> onNavigateBack.invoke()
            is ForgotPasswordEvent.NavigateToOtpVerification -> navigateToOtpVerification.invoke(
                event.email,
            )

            is ForgotPasswordEvent.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    ForgotPasswordDialogs(
        dialogState = state.dialogState,
        onDismissRequest = remember(viewModel) {
            { viewModel.trySendAction(ForgotPasswordAction.ErrorDialogDismiss) }
        },
    )

    ForgotPasswordScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
        onAction = remember(viewModel) {
            { viewModel.trySendAction(it) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForgotPasswordScreen(
    state: ForgotPasswordState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    MifosScaffold(
        snackbarHostState = snackbarHostState,
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MifosTopAppBar(
                title = "Forgot Password",
                scrollBehavior = scrollBehavior,
                navigationIcon = MifosIcons.Back,
                navigationIconContentDescription = "Go Back",
                onNavigationIconClick = {
                    onAction(ForgotPasswordAction.BackButtonClicked)
                },
            )
        },
    ) { paddingValues ->
        ForgotPasswordContent(
            state = state,
            onAction = onAction,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@Composable
private fun ForgotPasswordDialogs(
    dialogState: ForgotPasswordState.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        is ForgotPasswordState.DialogState.Error -> MifosBasicDialog(
            visibilityState = BasicDialogState.Shown(
                message = dialogState.message,
            ),
            onDismissRequest = onDismissRequest,
        )

        is ForgotPasswordState.DialogState.Loading -> MifosLoadingDialog(
            visibilityState = LoadingDialogState.Shown,
        )

        null -> Unit
    }
}

@Composable
private fun ForgotPasswordContent(
    state: ForgotPasswordState,
    modifier: Modifier = Modifier,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            modifier = Modifier
                .padding(top = 24.dp),
            text = "Enter your email address to reset your password",
            style = styleNormal18sp.copy(color = grey),
        )
        Spacer(modifier = Modifier.padding(top = 32.dp))
        MifosOutlinedTextField(
            label = "Email",
            value = state.email,
            onValueChange = {
                onAction(ForgotPasswordAction.EmailChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.padding(top = 24.dp))

        val isResetButtonEnabled = state.email.isNotEmpty() && state.isEmailValid

        MifosButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            enabled = isResetButtonEnabled,
            onClick = {
                onAction(ForgotPasswordAction.SendOtpClicked)
            },
            contentPadding = PaddingValues(12.dp),
        ) {
            Text(
                text = "SEND OTP",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Preview
@Composable
private fun ForgotPasswordScreenPreview() {
    MifosTheme {
        ForgotPasswordScreen(
            state = ForgotPasswordState(),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

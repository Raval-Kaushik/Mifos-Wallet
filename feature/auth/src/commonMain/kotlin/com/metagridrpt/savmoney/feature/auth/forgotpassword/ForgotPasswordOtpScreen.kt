package com.metagridrpt.savmoney.feature.auth.forgotpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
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
import com.metagridrpt.savmoney.core.designsystem.component.NavigationIcon
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.designsystem.theme.MifosTheme
import com.metagridrpt.savmoney.core.designsystem.theme.grey
import com.metagridrpt.savmoney.core.designsystem.theme.styleNormal18sp
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ForgotPasswordOtpScreen(
    onNavigateBack: () -> Unit,
    navigateToResetPassword: (String) -> Unit,
    email: String,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordOtpViewModel = koinViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Set the email from navigation
    remember(viewModel, email) {
        viewModel.setEmail(email)
        true
    }

    EventsEffect(viewModel) { event ->
        when (event) {
            is ForgotPasswordOtpEvent.NavigateBack -> onNavigateBack.invoke()
            is ForgotPasswordOtpEvent.NavigateToResetPassword -> navigateToResetPassword.invoke(
                event.email,
            )

            is ForgotPasswordOtpEvent.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    ForgotPasswordOtpDialogs(
        dialogState = state.dialogState,
        onDismissRequest = remember(viewModel) {
            { viewModel.trySendAction(ForgotPasswordOtpAction.ErrorDialogDismiss) }
        },
    )

    ForgotPasswordOtpScreen(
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
private fun ForgotPasswordOtpScreen(
    state: ForgotPasswordOtpState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAction: (ForgotPasswordOtpAction) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    MifosScaffold(
        snackbarHostState = snackbarHostState,
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MifosTopAppBar(
                title = "Verify OTP",
                scrollBehavior = scrollBehavior,
                navigationIcon = NavigationIcon(
                    navigationIcon = MifosIcons.Back,
                    navigationIconContentDescription = "Go Back",
                    onNavigationIconClick = {
                        onAction(ForgotPasswordOtpAction.BackButtonClicked)
                    },
                ),
            )
        },
    ) { paddingValues ->
        ForgotPasswordOtpContent(
            state = state,
            onAction = onAction,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@Composable
private fun ForgotPasswordOtpDialogs(
    dialogState: ForgotPasswordOtpState.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        is ForgotPasswordOtpState.DialogState.Error -> MifosBasicDialog(
            visibilityState = BasicDialogState.Shown(
                message = dialogState.message,
            ),
            onDismissRequest = onDismissRequest,
        )

        is ForgotPasswordOtpState.DialogState.Loading -> MifosLoadingDialog(
            visibilityState = LoadingDialogState.Shown,
        )

        null -> Unit
    }
}

@Composable
private fun ForgotPasswordOtpContent(
    state: ForgotPasswordOtpState,
    modifier: Modifier = Modifier,
    onAction: (ForgotPasswordOtpAction) -> Unit,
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
                .padding(top = 16.dp),
            text = "We've sent a verification code to ${state.email}",
            style = styleNormal18sp.copy(color = grey),
        )

        Spacer(modifier = Modifier.padding(top = 32.dp))

        MifosOutlinedTextField(
            label = "Enter OTP",
            value = state.otp,
            onValueChange = {
                onAction(ForgotPasswordOtpAction.OtpChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.padding(top = 16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Didn't receive the code? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            val resendText = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                    ),
                ) {
                    append("Resend OTP")
                }
            }

            ClickableText(
                text = resendText,
                style = MaterialTheme.typography.bodyMedium,
                onClick = {
                    onAction(ForgotPasswordOtpAction.ResendOtpClicked)
                },
            )
        }

        Spacer(modifier = Modifier.padding(top = 24.dp))

        val isVerifyButtonEnabled = state.otp.length == 6

        MifosButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            enabled = isVerifyButtonEnabled,
            onClick = {
                onAction(ForgotPasswordOtpAction.VerifyOtpClicked)
            },
            contentPadding = PaddingValues(12.dp),
        ) {
            Text(
                text = "VERIFY OTP",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Preview
@Composable
private fun ForgotPasswordOtpScreenPreview() {
    MifosTheme {
        ForgotPasswordOtpScreen(
            state = ForgotPasswordOtpState(email = "user@example.com"),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

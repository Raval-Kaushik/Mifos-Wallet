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
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.component.MifosTopAppBar
import com.metagridrpt.savmoney.core.designsystem.component.NavigationIcon
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.designsystem.theme.MifosTheme
import com.metagridrpt.savmoney.core.designsystem.theme.grey
import com.metagridrpt.savmoney.core.designsystem.theme.styleNormal18sp
import com.metagridrpt.savmoney.core.ui.MifosPasswordField
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ResetPasswordScreen(
    onNavigateBack: () -> Unit,
    navigateToLogin: (String) -> Unit,
    email: String,
    modifier: Modifier = Modifier,
    viewModel: ResetPasswordViewModel = koinViewModel(),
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
            is ResetPasswordEvent.NavigateBack -> onNavigateBack.invoke()
            is ResetPasswordEvent.NavigateToLogin -> navigateToLogin.invoke(event.email)
            is ResetPasswordEvent.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    ResetPasswordDialogs(
        dialogState = state.dialogState,
        onDismissRequest = remember(viewModel) {
            { viewModel.trySendAction(ResetPasswordAction.ErrorDialogDismiss) }
        },
    )

    ResetPasswordScreen(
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
private fun ResetPasswordScreen(
    state: ResetPasswordState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAction: (ResetPasswordAction) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    MifosScaffold(
        snackbarHostState = snackbarHostState,
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MifosTopAppBar(
                title = "Reset Password",
                scrollBehavior = scrollBehavior,
                navigationIcon = NavigationIcon(
                    navigationIcon = MifosIcons.Back,
                    navigationIconContentDescription = "Go Back",
                    onNavigationIconClick = {
                        onAction(ResetPasswordAction.BackButtonClicked)
                    },
                ),
            )
        },
    ) { paddingValues ->
        ResetPasswordContent(
            state = state,
            onAction = onAction,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        )
    }
}

@Composable
private fun ResetPasswordDialogs(
    dialogState: ResetPasswordState.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        is ResetPasswordState.DialogState.Error -> MifosBasicDialog(
            visibilityState = BasicDialogState.Shown(
                message = dialogState.message,
            ),
            onDismissRequest = onDismissRequest,
        )

        is ResetPasswordState.DialogState.Loading -> MifosLoadingDialog(
            visibilityState = LoadingDialogState.Shown,
        )

        null -> Unit
    }
}

@Composable
private fun ResetPasswordContent(
    state: ResetPasswordState,
    modifier: Modifier = Modifier,
    onAction: (ResetPasswordAction) -> Unit,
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
            text = "Your identity has been verified. Set your new password.",
            style = styleNormal18sp.copy(color = grey),
        )

        Spacer(modifier = Modifier.padding(top = 32.dp))

        MifosPasswordField(
            label = "New Password",
            value = state.password,
            onValueChange = {
                onAction(ResetPasswordAction.PasswordChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
            showPassword = state.isPasswordVisible,
            showPasswordChange = {
                onAction(ResetPasswordAction.TogglePasswordVisibility)
            },
        )

        Spacer(modifier = Modifier.padding(top = 16.dp))

        MifosPasswordField(
            label = "Confirm Password",
            value = state.confirmPassword,
            onValueChange = {
                onAction(ResetPasswordAction.ConfirmPasswordChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
            showPassword = state.isConfirmPasswordVisible,
            showPasswordChange = {
                onAction(ResetPasswordAction.ToggleConfirmPasswordVisibility)
            },
        )

        if (state.passwordError.isNotEmpty()) {
            Text(
                text = state.passwordError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(modifier = Modifier.padding(top = 24.dp))

        val isResetButtonEnabled = state.password.isNotEmpty() &&
            state.confirmPassword.isNotEmpty() &&
            state.password == state.confirmPassword

        MifosButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            enabled = isResetButtonEnabled,
            onClick = {
                onAction(ResetPasswordAction.ResetPasswordClicked)
            },
            contentPadding = PaddingValues(12.dp),
        ) {
            Text(
                text = "RESET PASSWORD",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Preview
@Composable
private fun ResetPasswordScreenPreview() {
    MifosTheme {
        ResetPasswordScreen(
            state = ResetPasswordState(email = "user@example.com"),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

package com.metagridrpt.savmoney.library.passcode

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import com.metagridrpt.savmoney.library.passcode.component.MifosIcon
import com.metagridrpt.savmoney.library.passcode.component.PasscodeForgotButton
import com.metagridrpt.savmoney.library.passcode.component.PasscodeHeader
import com.metagridrpt.savmoney.library.passcode.component.PasscodeKeys
import com.metagridrpt.savmoney.library.passcode.component.PasscodeMismatchedDialog
import com.metagridrpt.savmoney.library.passcode.component.PasscodeSkipButton
import com.metagridrpt.savmoney.library.passcode.component.PasscodeToolbar
import com.metagridrpt.savmoney.library.passcode.theme.blueTint
import com.metagridrpt.savmoney.library.passcode.utility.Constants.PASSCODE_LENGTH
import com.metagridrpt.savmoney.library.passcode.utility.ShakeAnimation.performShakeAnimation
import com.metagridrpt.savmoney.library.passcode.viewmodels.ChangeStep
import com.metagridrpt.savmoney.library.passcode.viewmodels.PasscodeAction
import com.metagridrpt.savmoney.library.passcode.viewmodels.PasscodeEvent
import com.metagridrpt.savmoney.library.passcode.viewmodels.PasscodeViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PasscodeScreen(
    onForgotButton: () -> Unit,
    onSkipButton: () -> Unit,
    onPasscodeConfirm: (String) -> Unit,
    onPasscodeRejected: () -> Unit,
    mode: String = MODE_VERIFY,
    modifier: Modifier = Modifier,
    viewModel: PasscodeViewModel = koinViewModel(),
    onBiometricAuthRequest: (() -> Unit)? = null,
    isBiometricAvailable: Boolean = false,
    canUseBiometric: Boolean = true,
    isBiometricEnabled: Boolean = true,
) {
    val scope = rememberCoroutineScope()
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val xShake = remember { Animatable(initialValue = 0.0F) }
    var passcodeRejectedDialogVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var biometricPromptShown by remember { mutableStateOf(false) }

    // Handle events from ViewModel
    EventsEffect(viewModel) { event ->
        when (event) {
            is PasscodeEvent.PasscodeConfirmed -> {
                // When passcode is confirmed, navigate away
                if (mode == MODE_CHANGE) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Successfully changed passcode")
                        onPasscodeConfirm(event.passcode)
                    }
                } else {
                    onPasscodeConfirm(event.passcode)
                }
            }

            is PasscodeEvent.PasscodeRejected -> {
                passcodeRejectedDialogVisible = true
                errorMessage = when {
                    mode == MODE_CHANGE && !state.hasPasscode ->
                        "You don't have a passcode set yet. Please set a passcode first."

                    mode == MODE_CHANGE && state.changeStep == ChangeStep.VerifyOld ->
                        "Invalid current passcode. Please try again."

                    mode == MODE_CHANGE && state.changeStep == ChangeStep.ConfirmNew ->
                        "Passcodes don't match. Please try again."

                    state.isPasscodeAlreadySet ->
                        "Incorrect passcode. Please try again."

                    else ->
                        "Passcodes don't match. Please try again."
                }
                scope.launch {
                    performShakeAnimation(xShake)
                }
            }
        }
    }

    if (passcodeRejectedDialogVisible) {
        PasscodeMismatchedDialog(
            visible = true,
            errorMessage = errorMessage,
            onDismiss = {
                passcodeRejectedDialogVisible = false
                viewModel.trySendAction(PasscodeAction.Restart)
            },
        )
    }

    val shouldShowBiometric =
        state.hasPasscode && isBiometricAvailable == true && isBiometricEnabled && !biometricPromptShown
    if (shouldShowBiometric && canUseBiometric) {
        LaunchedEffect(Unit) {
            onBiometricAuthRequest?.invoke()
            biometricPromptShown = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PasscodeToolbar(
                activeStep = state.activeStep,
                hasPasscode = state.hasPasscode,
                mode = mode,
                changeStep = state.changeStep,
            )
            PasscodeSkipButton(
                hasPassCode = state.hasPasscode,
                onSkipButton = onSkipButton,
                mode = mode,
            )
            MifosIcon(modifier = Modifier.fillMaxWidth())
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PasscodeHeader(
                    activeStep = state.activeStep,
                    isPasscodeAlreadySet = state.hasPasscode,
                    mode = mode,
                    changeStep = state.changeStep,
                )
                PasscodeView(
                    togglePasscodeVisibility = {
                        viewModel.trySendAction(PasscodeAction.TogglePasscodeVisibility)
                    },
                    filledDots = state.filledDots,
                    passcodeVisible = state.passcodeVisible,
                    currentPasscode = state.currentPasscodeInput,
                    xShake = xShake,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            PasscodeKeys(
                enterKey = { key ->
                    viewModel.trySendAction(PasscodeAction.EnterKey(key))
                },
                deleteKey = {
                    viewModel.trySendAction(PasscodeAction.DeleteKey)
                },
                deleteAllKeys = {
                    viewModel.trySendAction(PasscodeAction.DeleteAllKeys)
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            PasscodeForgotButton(
                hasPassCode = state.hasPasscode,
                onForgotPassword = onForgotButton,
                mode = mode,
            )

            if (state.hasPasscode && isBiometricAvailable == true && isBiometricEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    IconButton(
                        onClick = { onBiometricAuthRequest?.invoke() },
                        enabled = canUseBiometric,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Fingerprint Authentication",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PasscodeView(
    togglePasscodeVisibility: () -> Unit,
    filledDots: Int,
    passcodeVisible: Boolean,
    currentPasscode: String,
    xShake: Animatable<Float, *>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.offset { IntOffset(xShake.value.toInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(
                space = 26.dp,
                alignment = Alignment.CenterHorizontally,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(PASSCODE_LENGTH) { dotIndex ->
                if (passcodeVisible && dotIndex < currentPasscode.length) {
                    Text(
                        text = currentPasscode[dotIndex].toString(),
                        color = blueTint,
                    )
                } else {
                    val isFilledDot = dotIndex + 1 <= filledDots
                    val dotColor = animateColorAsState(
                        if (isFilledDot) blueTint else Color.Gray,
                        label = "",
                    )

                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(
                                color = dotColor.value,
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }

        IconButton(
            onClick = togglePasscodeVisibility,
            modifier = Modifier.padding(start = 10.dp),
        ) {
            Icon(
                imageVector = if (passcodeVisible) {
                    Icons.Filled.Visibility
                } else {
                    Icons.Filled.VisibilityOff
                },
                contentDescription = null,
            )
        }
    }
}

@Composable
fun PasscodeMismatchedDialog(
    visible: Boolean,
    errorMessage: String,
    onDismiss: () -> Unit,
) {
    if (visible) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Passcode Mismatched") },
            text = { Text(errorMessage) },
            confirmButton = {
                androidx.compose.material3.Button(onClick = onDismiss) {
                    Text("OK")
                }
            },
        )
    }
}

@Preview
@Composable
private fun PasscodeScreenPreview() {
    PasscodeScreen(
        onForgotButton = {},
        onSkipButton = {},
        onPasscodeConfirm = {},
        onPasscodeRejected = {},
    )
}

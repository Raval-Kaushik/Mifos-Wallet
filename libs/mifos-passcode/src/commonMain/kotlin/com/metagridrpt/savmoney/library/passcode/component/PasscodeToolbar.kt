package com.metagridrpt.savmoney.library.passcode.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.library.passcode.MODE_CHANGE
import com.metagridrpt.savmoney.library.passcode.theme.blueTint
import com.metagridrpt.savmoney.library.passcode.utility.Step
import com.metagridrpt.savmoney.library.passcode.viewmodels.ChangeStep
import mobile_wallet.libs.mifos_passcode.generated.resources.Res
import mobile_wallet.libs.mifos_passcode.generated.resources.lib_mifos_passcode_cancel
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_exit
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_exit_message
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PasscodeToolbar(
    activeStep: Step,
    hasPasscode: Boolean,
    mode: String = "",
    changeStep: ChangeStep = ChangeStep.VerifyOld,
    modifier: Modifier = Modifier,
) {
    var exitWarningDialogVisible by remember { mutableStateOf(false) }

    AnimatedVisibility(exitWarningDialogVisible) {
        ExitWarningDialog(
            visible = exitWarningDialogVisible,
            onConfirm = {},
            onDismiss = {
                exitWarningDialogVisible = false
            },
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        if (!hasPasscode) {
            PasscodeStepIndicator(
                activeStep = activeStep,
            )
        } else if (mode == MODE_CHANGE) {
            ChangePasscodeStepIndicator(changeStep)
        }
    }
}

@Composable
private fun ChangePasscodeStepIndicator(changeStep: ChangeStep) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val step1Color = animateColorAsState(
            if (changeStep == ChangeStep.VerifyOld) blueTint else Color.Gray,
            label = "",
        )
        val step2Color = animateColorAsState(
            if (changeStep == ChangeStep.EnterNew) blueTint else Color.Gray,
            label = "",
        )
        val step3Color = animateColorAsState(
            if (changeStep == ChangeStep.ConfirmNew) blueTint else Color.Gray,
            label = "",
        )

        Box(
            modifier = Modifier
                .size(
                    width = 72.dp,
                    height = 4.dp,
                )
                .background(
                    color = step1Color.value,
                    shape = MaterialTheme.shapes.medium,
                ),
        )
        Box(
            modifier = Modifier
                .size(
                    width = 72.dp,
                    height = 4.dp,
                )
                .background(
                    color = step2Color.value,
                    shape = MaterialTheme.shapes.medium,
                ),
        )
        Box(
            modifier = Modifier
                .size(
                    width = 72.dp,
                    height = 4.dp,
                )
                .background(
                    color = step3Color.value,
                    shape = MaterialTheme.shapes.medium,
                ),
        )
    }
}

@Composable
private fun ExitWarningDialog(
    visible: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (visible) {
        AlertDialog(
            shape = MaterialTheme.shapes.large,
            containerColor = Color.White,
            title = {
                Text(
                    text = stringResource(Res.string.library_mifos_passcode_exit_message),
                    color = Color.Black,
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(text = stringResource(Res.string.library_mifos_passcode_exit))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.lib_mifos_passcode_cancel))
                }
            },
            onDismissRequest = onDismiss,
        )
    }
}

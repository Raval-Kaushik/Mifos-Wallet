package com.metagridrpt.savmoney.library.passcode.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.library.passcode.MODE_CHANGE
import com.metagridrpt.savmoney.library.passcode.theme.forgotButtonStyle
import com.metagridrpt.savmoney.library.passcode.theme.skipButtonStyle
import mobile_wallet.libs.mifos_passcode.generated.resources.Res
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_forgot_passcode
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_skip
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PasscodeSkipButton(
    hasPassCode: Boolean,
    onSkipButton: () -> Unit,
    mode: String = "",
    modifier: Modifier = Modifier,
) {
    // Don't show skip button in change passcode mode or if passcode already exists
    if (!hasPassCode && mode != MODE_CHANGE) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = { onSkipButton.invoke() },
            ) {
                Text(
                    text = stringResource(Res.string.library_mifos_passcode_skip),
                    style = skipButtonStyle,
                )
            }
        }
    }
}

@Composable
internal fun PasscodeForgotButton(
    hasPassCode: Boolean,
    onForgotPassword: () -> Unit,
    mode: String = "",
    modifier: Modifier = Modifier,
) {
    // Only show the buttons when we have a passcode AND we're not in change mode
    if (hasPassCode && mode != MODE_CHANGE) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            TextButton(
                onClick = { onForgotPassword() },
            ) {
                Text(
                    text = stringResource(Res.string.library_mifos_passcode_forgot_passcode),
                    style = forgotButtonStyle,
                )
            }
        }
    }
}

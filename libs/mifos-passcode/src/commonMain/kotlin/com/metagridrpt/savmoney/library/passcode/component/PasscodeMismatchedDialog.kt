package com.metagridrpt.savmoney.library.passcode.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import mobile_wallet.libs.mifos_passcode.generated.resources.Res
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_do_not_match
import mobile_wallet.libs.mifos_passcode.generated.resources.library_mifos_passcode_try_again
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PasscodeMismatchedDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    errorMessage: String = stringResource(Res.string.library_mifos_passcode_do_not_match),
) {
    if (visible) {
        AlertDialog(
            shape = MaterialTheme.shapes.large,
            containerColor = Color.White,
            title = {
                Text(
                    text = "Passcode Error",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = errorMessage,
                    color = Color.Black,
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(Res.string.library_mifos_passcode_try_again),
                        color = Color.Black,
                    )
                }
            },
            onDismissRequest = onDismiss,
        )
    }
}

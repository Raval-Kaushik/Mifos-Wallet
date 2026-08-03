package com.metagridrpt.savmoney.library.passcode.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import mobile_wallet.libs.mifos_passcode.generated.resources.Res
import mobile_wallet.libs.mifos_passcode.generated.resources.lib_mifos_passcode_lato_black
import mobile_wallet.libs.mifos_passcode.generated.resources.lib_mifos_passcode_lato_bold
import mobile_wallet.libs.mifos_passcode.generated.resources.lib_mifos_passcode_lato_regular
import org.jetbrains.compose.resources.Font

@Composable
fun getFontFamily() = FontFamily(
    Font(Res.font.lib_mifos_passcode_lato_regular, FontWeight.Normal, FontStyle.Normal),
    Font(Res.font.lib_mifos_passcode_lato_bold, FontWeight.Bold, FontStyle.Normal),
    Font(Res.font.lib_mifos_passcode_lato_black, FontWeight.Black, FontStyle.Normal),
)

@Composable
fun getTypography(): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = getFontFamily(),
            fontWeight = FontWeight.Black,
            fontSize = 34.sp,
        ),
    )
}

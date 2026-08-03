package com.metagridrpt.savmoney.feature.qr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.metagridrpt.savmoney.core.ui.EmptyContentScreen
import com.metagridrpt.savmoney.feature.qr.CodeType

@Composable
actual fun QrCodeScanner(
    types: List<CodeType>,
    modifier: Modifier,
    onScanned: (String) -> Boolean,
) {
    EmptyContentScreen(
        title = "Oops!",
        subTitle = "QR code scanning is not supported on desktop yet.",
    )
}

package com.metagridrpt.savmoney.feature.qr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.metagridrpt.savmoney.feature.qr.CodeType

@Composable
actual fun QrCodeScanner(
    types: List<CodeType>,
    modifier: Modifier,
    onScanned: (String) -> Boolean,
) {
    UiScannerView(
        modifier = modifier,
        onScanned = onScanned,
        allowedMetadataTypes = types.toFormat(),
    )
}

package com.metagridrpt.savmoney.feature.qr

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.metagridrpt.savmoney.feature.qr.CodeType

@Composable
actual fun QrCodeScanner(
    types: List<CodeType>,
    modifier: Modifier,
    onScanned: (String) -> Boolean,
) {
    val analyzer = remember {
        BarcodeAnalyzer(types.toFormat(), onScanned)
    }

    CameraView(modifier, analyzer)
}

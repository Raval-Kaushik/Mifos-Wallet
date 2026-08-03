package com.savmoney.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.metagridrpt.savmoney.shared.di.initKoin
import com.metagridrpt.savmoney.shared.MifosPaySharedApp

@Suppress("ktlint:standard:function-naming")
fun MifosViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    },
) {
    MifosPaySharedApp()
}

package com.metagridrpt.savmoney.core.ui.utils

import androidx.compose.ui.graphics.ImageBitmap

expect object ShareUtils {

    fun shareText(text: String)

    suspend fun shareImage(title: String, image: ImageBitmap)

    suspend fun shareImage(title: String, byte: ByteArray)
}

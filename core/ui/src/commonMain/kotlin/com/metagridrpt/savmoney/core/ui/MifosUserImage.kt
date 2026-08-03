package com.metagridrpt.savmoney.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.metagridrpt.savmoney.core.designsystem.component.MifosTextUserImage

@Composable
fun MifosUserImage(
    modifier: Modifier = Modifier,
    bitmap: ImageBitmap? = null,
    username: String? = null,
) {
    if (bitmap == null) {
        MifosTextUserImage(
            text = username?.firstOrNull()?.toString() ?: "J",
            modifier = modifier,
        )
    } else {
        Image(
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            bitmap = bitmap,
            contentDescription = "Profile Image",
            contentScale = ContentScale.Crop,
        )
    }
}

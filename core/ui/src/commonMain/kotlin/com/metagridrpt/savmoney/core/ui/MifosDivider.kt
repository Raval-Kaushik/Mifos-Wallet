package com.metagridrpt.savmoney.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.designsystem.theme.NewUi

@Composable
fun MifosDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = NewUi.onSurface.copy(alpha = 0.05f),
) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth(),
        thickness = thickness,
        color = color,
    )
}

package com.metagridrpt.savmoney.feature.savedcards.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object CardConfig {
    val logoSize: Dp = 60.dp
    val logoTint: Color? = null
    val logoEnterTransition: EnterTransition = fadeIn() + expandIn()
    val logoExitTransition: ExitTransition = fadeOut() + shrinkOut()

    val dotRadius = 4.dp
    val spaceBetweenDots = 8.dp
    val spaceBetweenGroups = 16.dp
}

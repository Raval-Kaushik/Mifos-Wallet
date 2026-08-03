package com.metagridrpt.savmoney.feature.standing.instruction.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction

@Composable
fun PriorityChip(
    priority: StandingInstruction.Option,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, contentColor) = when (priority.id) {
        1L -> Color(0xFFFF4444) to Color.White
        2L -> Color(0xFFFF8800) to Color.White
        3L -> Color(0xFFFFBB33) to Color.Black
        4L -> Color(0xFF99CC00) to Color.White
        else -> Color.Gray to Color.White
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = backgroundColor,
        contentColor = contentColor,
    ) {
        Text(
            text = priority.value,
            modifier = Modifier.padding(4.dp),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
        )
    }
}

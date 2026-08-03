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
fun InstructionTypeChip(
    type: StandingInstruction.Option,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, contentColor) = when (type.id) {
        1L -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        2L -> Color(0xFFF3E5F5) to Color(0xFF7B1FA2)
        else -> Color(0xFFF5F5F5) to Color(0xFF616161)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = backgroundColor,
        contentColor = contentColor,
    ) {
        Text(
            text = type.value,
            modifier = Modifier.padding(4.dp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

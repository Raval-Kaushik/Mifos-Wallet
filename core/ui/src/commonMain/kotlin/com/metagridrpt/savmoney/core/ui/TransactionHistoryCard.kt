package com.metagridrpt.savmoney.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.designsystem.theme.NewUi
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction

@Composable
fun TransactionHistoryCard(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier,
    showLeadingIcon: Boolean = false,
    showViewAll: Boolean = true,
    showOnlyTransactions: Boolean = true,
    onViewTransaction: (Long, Long) -> Unit,
    onClickViewAll: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            if (showOnlyTransactions) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Transaction History",
                        color = NewUi.primaryColor,
                        fontWeight = FontWeight(500),
                    )

                    AnimatedVisibility(showViewAll) {
                        Box(
                            modifier = Modifier.clickable(
                                onClick = onClickViewAll,
                            ),
                        ) {
                            Text(
                                text = "See All",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight(300),
                            )
                        }
                    }
                }
            }

            transactions.forEachIndexed { i, transaction ->
                TransactionItem(
                    transaction = transaction,
                    onClick = onViewTransaction,
                    showLeadingIcon = showLeadingIcon,
                )

                if (i != transactions.size - 1) {
                    MifosDivider(modifier = Modifier.padding(horizontal = 6.dp))
                }
            }

            if (transactions.isEmpty()) {
                Text(
                    text = "No transactions found",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight(300),
                )
            }
        }
    }
}

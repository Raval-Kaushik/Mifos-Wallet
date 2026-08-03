package com.metagridrpt.savmoney.feature.invoices

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.ui.AvatarBox
import mobile_wallet.feature.invoices.generated.resources.Res
import mobile_wallet.feature.invoices.generated.resources.ic_check
import mobile_wallet.feature.invoices.generated.resources.ic_remove
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun InvoiceItem(
    invoice: Invoice,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth(),
        onClick = {
            onClick(invoice.id)
        },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
        ),
    ) {
        ListItem(
            headlineContent = {
                Text(text = invoice.title)
            },
            supportingContent = {
                Text(text = "${invoice.date} | ${invoice.consumerName}")
            },
            leadingContent = {
                AvatarBox(
                    icon = vectorResource(
                        if (invoice.status == 0L) {
                            Res.drawable.ic_remove
                        } else {
                            Res.drawable.ic_check
                        },
                    ),
                    contentColor = if (invoice.status == 1L) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            },
            trailingContent = {
                Text(
                    text = invoice.amount.toString(),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall,
                )
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent,
            ),
        )
    }
}

@Preview
@Composable
private fun PreviewInvoiceItem() {
    InvoiceItem(
        invoice = Invoice(
            id = 6597,
            clientId = 3986,
            consumerId = "fusce",
            consumerName = "Lara Shepherd",
            amount = 2.3,
            itemsBought = "quaestio",
            status = 8907,
            transactionId = "sem",
            invoiceId = 5209,
            title = "interdum",
            date = "quem",
            createdAt = listOf(),
            updatedAt = listOf(),
        ),
        onClick = {},
    )
}

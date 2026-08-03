package com.metagridrpt.savmoney.feature.receipt

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metagridrpt.savmoney.core.common.CurrencyFormatter
import com.metagridrpt.savmoney.core.designsystem.component.MifosButton
import com.metagridrpt.savmoney.core.designsystem.component.MifosLoadingWheel
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.theme.NewUi
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.ui.AvatarBox
import com.metagridrpt.savmoney.core.ui.EmptyContentScreen
import mobile_wallet.feature.receipt.generated.resources.Res
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_amount
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_download
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_loading
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_receipt
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_share
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_transaction_receipt
import mobile_wallet.feature.receipt.generated.resources.feature_receipt_transfer
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ReceiptScreenRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    transactionId: String = "",
    viewModel: ReceiptViewModel = koinViewModel(
        parameters = { parametersOf(transactionId) },
    ),
) {
    val receiptUiState by viewModel.receiptUiState.collectAsState()

    ReceiptScreen(
        uiState = receiptUiState,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@Composable
@VisibleForTesting
internal fun ReceiptScreen(
    uiState: ReceiptUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MifosScaffold(
        backPress = onBackClick,
        topBarTitle = stringResource(Res.string.feature_receipt_transaction_receipt),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(it),
        ) {
            when (uiState) {
                is ReceiptUiState.Loading -> {
                    MifosLoadingWheel(
                        contentDesc = stringResource(Res.string.feature_receipt_loading),
                    )
                }

                is ReceiptUiState.Error -> {
                    EmptyContentScreen(
                        title = "Oops!",
                        subTitle = uiState.message,
                    )
                }

                is ReceiptUiState.Success -> {
                    ReceiptContent(
                        transaction = uiState.transaction,
                        receiptLink = uiState.receiptLink,
                        onShare = { /* TODO: Implement sharing functionality */ },
                        onDownload = { /* TODO: Implement download functionality */ },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ReceiptContent(
    transaction: Transaction,
    receiptLink: String,
    onShare: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Main Receipt Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Receipt Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(Res.string.feature_receipt_receipt),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = "Transaction ID: ${transaction.transactionId}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Date: ${transaction.date}",
                        style = MaterialTheme.typography.bodyMedium,
                    )

                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        color = NewUi.onSurface.copy(0.15f),
                    )
                }

                // Transaction Amount
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                    ).padding(16.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.feature_receipt_amount),
                        style = MaterialTheme.typography.labelMedium,
                    )

                    val amount = CurrencyFormatter.format(
                        transaction.amount,
                        currencyCode = transaction.currency.code,
                        maximumFractionDigits = null,
                    )

                    Text(
                        text = amount,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = stringResource(Res.string.feature_receipt_transfer),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    color = NewUi.onSurface.copy(0.15f),
                )

                // Account Info
                Column {
                    Text(
                        text = "Account Details",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )

                    ListItem(
                        headlineContent = {
                            Text(text = "Account ID: ${transaction.accountId}")
                        },
                        supportingContent = {
                            Text(text = "Account No: ${transaction.accountNo}")
                        },
                        leadingContent = {
                            AvatarBox(name = transaction.accountNo)
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                        ),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mobile Wallet Account",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    color = NewUi.onSurface.copy(0.15f),
                )

                // To Account
                Column {
                    Text(
                        text = "TO",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )

                    ListItem(
                        headlineContent = {
                            Text(text = "Recipient")
                        },
                        supportingContent = {
                            Text(text = "Transaction ID: ${transaction.transactionId}")
                        },
                        leadingContent = {
                            AvatarBox(name = "Recipient")
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                        ),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mobile Wallet Transfer",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    color = NewUi.onSurface.copy(0.15f),
                )

                // Status info
                Column(
                    modifier = Modifier.fillMaxWidth().background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                    ).padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Transaction Type",
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        Text(
                            text = transaction.transactionType.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = when (transaction.transactionType) {
                                    com.metagridrpt.savmoney.core.model.savingsaccount.TransactionType.CREDIT -> MaterialTheme.colorScheme.primary
                                    com.metagridrpt.savmoney.core.model.savingsaccount.TransactionType.DEBIT -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                            ),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Receipt Link
                if (receiptLink.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        color = NewUi.onSurface.copy(0.15f),
                    )

                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "Receipt Link",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )

                        Text(
                            text = receiptLink,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MifosButton(
                onClick = onShare,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = stringResource(Res.string.feature_receipt_share))
            }

            MifosButton(
                onClick = onDownload,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = stringResource(Res.string.feature_receipt_download))
            }
        }
    }
}

package com.metagridrpt.savmoney.feature.history.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.metagridrpt.savmoney.core.designsystem.component.MifosLoadingWheel
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.ui.EmptyContentScreen
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import com.metagridrpt.savmoney.feature.history.components.TransactionDetail
import com.metagridrpt.savmoney.feature.receipt.navigation.navigateToReceipt
import mobile_wallet.feature.history.generated.resources.Res
import mobile_wallet.feature.history.generated.resources.feature_history_error
import mobile_wallet.feature.history.generated.resources.feature_history_error_oops
import mobile_wallet.feature.history.generated.resources.feature_history_loading
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TransactionDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: TransactionDetailViewModel = koinViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    EventsEffect(viewModel) { event ->
        when (event) {
            TransactionDetailEvent.OnNavigateBack -> onNavigateBack.invoke()
            TransactionDetailEvent.OnShareTransaction -> {
                // TODO:: Configure Share Image Functionality
            }
            is TransactionDetailEvent.OnViewReceipt -> {
                // Navigate to Receipt screen
                navController.navigateToReceipt(event.transactionId)
            }
        }
    }

    TransactionDetailScreenContent(
        state = state.viewState,
        modifier = modifier,
        onAction = remember(viewModel) {
            { action -> viewModel.trySendAction(action) }
        },
    )
}

@Composable
internal fun TransactionDetailScreenContent(
    state: TransactionDetailState.ViewState,
    modifier: Modifier = Modifier,
    onAction: (TransactionDetailAction) -> Unit,
) {
    MifosScaffold(
        backPress = { onAction(TransactionDetailAction.NavigateBack) },
        topBarTitle = "Transaction Details",
        actions = {
            IconButton(
                onClick = {
                    onAction(TransactionDetailAction.ShareTransaction)
                },
            ) {
                Icon(
                    imageVector = MifosIcons.OutlinedShare,
                    contentDescription = "Share",
                )
            }
        },
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(it),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                is TransactionDetailState.ViewState.Loading -> {
                    MifosLoadingWheel(
                        modifier = Modifier.align(Alignment.Center),
                        contentDesc = stringResource(Res.string.feature_history_loading),
                    )
                }

                is TransactionDetailState.ViewState.Error -> {
                    EmptyContentScreen(
                        title = stringResource(Res.string.feature_history_error_oops),
                        subTitle = stringResource(Res.string.feature_history_error),
                        modifier = Modifier.align(Alignment.Center),
                        iconTint = MaterialTheme.colorScheme.primary,
                    )
                }

                is TransactionDetailState.ViewState.Content -> {
                    TransactionDetailScreenContent(
                        state = state,
                        modifier = Modifier,
                        onAction = onAction,
                    )
                }
            }
        }
    }
}

@Composable
internal fun TransactionDetailScreenContent(
    state: TransactionDetailState.ViewState.Content,
    modifier: Modifier = Modifier,
    onAction: (TransactionDetailAction) -> Unit,
) {
    TransactionDetail(
        detail = state.transaction,
        modifier = modifier,
        onViewReceipt = { onAction(TransactionDetailAction.ViewReceipt) },
    )
}

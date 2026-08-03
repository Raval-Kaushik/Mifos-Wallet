package com.metagridrpt.savmoney.feature.settings.disablereason

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metagridrpt.savmoney.core.designsystem.component.BasicDialogState
import com.metagridrpt.savmoney.core.designsystem.component.MfLoadingWheel
import com.metagridrpt.savmoney.core.designsystem.component.MifosBasicDialog
import com.metagridrpt.savmoney.core.designsystem.component.MifosButton
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.theme.NewUi
import com.metagridrpt.savmoney.core.model.codes.CodeValue
import com.metagridrpt.savmoney.core.ui.EmptyContentScreen
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DisableReasonScreen(
    navigateBack: () -> Unit,
    onDisableSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DisableReasonViewModel = koinViewModel(),
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    EventsEffect(viewModel) { event ->
        when (event) {
            is DisableReasonEvent.NavigateBack -> navigateBack.invoke()
            is DisableReasonEvent.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }

            is DisableReasonEvent.DisableSuccess -> onDisableSuccess.invoke()
        }
    }

    DisableReasonScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
        onAction = remember(viewModel) {
            { viewModel.trySendAction(it) }
        },
    )
}

@Composable
internal fun DisableReasonScreen(
    state: DisableReasonState,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAction: (DisableReasonAction) -> Unit,
) {
    MifosScaffold(
        backPress = {
            onAction(DisableReasonAction.NavigateBack)
        },
        topBarTitle = "Disable Account",
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { paddingValues ->
        state.dialogState?.let { dialogState ->
            when (dialogState) {
                is DisableReasonState.DialogState.Confirmation -> {
                    MifosBasicDialog(
                        visibilityState = BasicDialogState.Shown(
                            title = "Confirm Disable Account",
                            message = "Are you sure you want to disable your account? This action cannot be undone.",
                        ),
                        onConfirm = dialogState.onConfirm,
                        onDismissRequest = dialogState.onDismiss,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            when (val viewState = state.viewState) {
                is DisableReasonState.ViewState.Loading -> {
                    MfLoadingWheel(
                        contentDesc = "Loading",
                        backgroundColor = MaterialTheme.colorScheme.surface,
                    )
                }

                is DisableReasonState.ViewState.Error -> {
                    EmptyContentScreen(
                        title = "Error",
                        subTitle = viewState.message,
                        modifier = Modifier,
                        iconTint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                is DisableReasonState.ViewState.Content -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "This is rare. Please tell us the issue you are facing",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp),
                        )

                        DisableReasonList(
                            reasons = viewState.reasons,
                            selectedReasonId = state.selectedReasonId,
                            onSelectReason = { reasonId ->
                                onAction(DisableReasonAction.SelectReason(reasonId))
                            },
                            modifier = Modifier.weight(1f),
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        MifosButton(
                            text = { Text(text = "PROCEED") },
                            onClick = { onAction(DisableReasonAction.DisableAccount) },
                            enabled = state.selectedReasonId != null && !state.isProcessing,
                            modifier = Modifier.fillMaxWidth(),
                            color = NewUi.primaryColor,
                        )

                        if (state.isProcessing) {
                            MfLoadingWheel(
                                contentDesc = "Processing",
                                backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisableReasonList(
    reasons: List<CodeValue>,
    selectedReasonId: Long?,
    onSelectReason: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (reasons.isEmpty()) {
        EmptyContentScreen(
            title = "No Reasons Available",
            subTitle = "There are no disable reasons available at the moment",
            modifier = modifier,
            iconTint = MaterialTheme.colorScheme.onSurface,
        )
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            items(reasons) { reason ->
                val isSelected = reason.id == selectedReasonId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = isSelected,
                            onClick = { reason.id?.let { onSelectReason(it) } },
                            role = Role.RadioButton,
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { reason.id?.let { onSelectReason(it) } },
                    )
                    Column(
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        reason.name?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        reason.description?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.metagridrpt.savmoney.feature.kyc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.metagridrpt.savmoney.core.designsystem.component.BasicDialogState
import com.metagridrpt.savmoney.core.designsystem.component.LoadingDialogState
import com.metagridrpt.savmoney.core.designsystem.component.MifosBasicDialog
import com.metagridrpt.savmoney.core.designsystem.component.MifosButton
import com.metagridrpt.savmoney.core.designsystem.component.MifosLoadingDialog
import com.metagridrpt.savmoney.core.designsystem.component.MifosLoadingWheel
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.component.MifosTab
import com.metagridrpt.savmoney.core.designsystem.component.MifosTextField
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.network.model.entity.noncore.Document
import com.metagridrpt.savmoney.core.ui.AvatarBox
import com.metagridrpt.savmoney.core.ui.utils.EventsEffect
import io.github.vinceglb.filekit.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.core.PickerMode
import io.github.vinceglb.filekit.core.PlatformFile
import kotlinx.coroutines.launch
import mobile_wallet.feature.kyc.generated.resources.Res
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_file_name
import mobile_wallet.feature.kyc.generated.resources.feature_kyc_submit
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun KYCLevel2Screen(
    navigateBack: () -> Unit,
    navigateToLevel3: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KYCLevel2ViewModel = koinViewModel(),
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    EventsEffect(viewModel) { event ->
        when (event) {
            is KycLevel2Event.OnNavigateBack -> navigateBack.invoke()
            KycLevel2Event.OnNavigateToLevel3 -> navigateToLevel3.invoke()
            is KycLevel2Event.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    KycLevel2Dialogs(
        dialogState = state.dialogState,
        onDismissRequest = remember(viewModel) {
            { viewModel.trySendAction(KycLevel2Action.DismissDialog) }
        },
    )

    KYCLevel2ScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        modifier = modifier.fillMaxSize(),
        onAction = remember(viewModel) {
            { viewModel.trySendAction(it) }
        },
    )
}

@Composable
internal fun KYCLevel2ScreenContent(
    state: KycLevel2State,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAction: (KycLevel2Action) -> Unit,
) {
    MifosScaffold(
        topBarTitle = "Upload Documents",
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
        backPress = {
            onAction(KycLevel2Action.NavigateBack)
        },
    ) { paddingValues ->
        KYCLevel2ScreenContent(
            state = state,
            onAction = onAction,
            modifier = Modifier.padding(paddingValues),
        )
    }
}

@Composable
private fun KYCLevel2ScreenContent(
    state: KycLevel2State,
    modifier: Modifier = Modifier,
    onAction: (KycLevel2Action) -> Unit,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var previousTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Documents", "Signature")

    // Clear data when tab changes
    if (selectedTabIndex != previousTabIndex) {
        previousTabIndex = selectedTabIndex
        onAction(KycLevel2Action.ClearUploadData)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
    ) {
        // Tab Row
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, title ->
                MifosTab(
                    selected = selectedTabIndex == index,
                    onClick = { if (selectedTabIndex != index) selectedTabIndex = index },
                    text = title,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (selectedTabIndex) {
                0 -> documentTabContent(state, onAction)
                1 -> signatureTabContent(onAction)
            }
        }
    }
}

// Helper extension function for document tab content
private fun LazyListScope.documentTabContent(
    state: KycLevel2State,
    onAction: (KycLevel2Action) -> Unit,
) {
    item {
        DocumentPicker { onAction(KycLevel2Action.FileChanged(it)) }
    }

    item {
        MifosTextField(
            value = state.name,
            label = stringResource(Res.string.feature_kyc_file_name),
            onValueChange = { onAction(KycLevel2Action.NameChanged(it)) },
            onClickClearIcon = { onAction(KycLevel2Action.NameChanged("")) },
        )
    }

    item {
        MifosTextField(
            value = state.description,
            label = "Description",
            onValueChange = { onAction(KycLevel2Action.DescriptionChanged(it)) },
            onClickClearIcon = { onAction(KycLevel2Action.DescriptionChanged("")) },
        )
    }

    item {
        MifosButton(
            onClick = { onAction(KycLevel2Action.SubmitClicked) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(Res.string.feature_kyc_submit))
        }
    }

    // Document list
    when {
        state.isLoadingDocuments -> {
            item {
                MifosLoadingWheel(
                    contentDesc = "Loading Documents",
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        state.documents.isEmpty() -> {
            item {
                EmptyDocumentsPlaceholder()
            }
        }

        else -> {
            items(
                items = state.documents,
                key = { it.id },
            ) { document ->
                DocumentItem(
                    document = document,
                    onDownload = { onAction(KycLevel2Action.DownloadDocument(it)) },
                    onRemove = { onAction(KycLevel2Action.DeleteDocument(it)) },
                )
            }
        }
    }
}

// Helper extension function for signature tab content
private fun LazyListScope.signatureTabContent(onAction: (KycLevel2Action) -> Unit) {
    item {
        SignaturePicker { file ->
            onAction(KycLevel2Action.FileChanged(file))
            onAction(KycLevel2Action.NameChanged("clientSignature"))
            onAction(KycLevel2Action.DescriptionChanged("User Signature"))
        }
    }

    item {
        MifosButton(
            onClick = {
                onAction(KycLevel2Action.SubmitClicked)
                onAction(KycLevel2Action.SetIsSignature(true))
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(Res.string.feature_kyc_submit))
        }
    }
}

@Composable
private fun EmptyDocumentsPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = MifosIcons.DataInfo,
                contentDescription = "No Documents",
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = "No documents uploaded yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DocumentItem(
    document: Document,
    modifier: Modifier = Modifier,
    onDownload: (Document) -> Unit = {},
    onRemove: (Document) -> Unit = {},
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Document Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MifosIcons.DataInfo,
                    contentDescription = "Document File Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }

            // Document Details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DocumentInfoRow("File Name:", document.fileName ?: "Unnamed Document")
                DocumentInfoRow("File Size:", formatFileSize(document.size), true)
            }

            // Action Icons
            DocumentActions(
                onDownload = { onDownload(document) },
                onRemove = { onRemove(document) },
            )
        }
    }
}

private fun formatFileSize(size: Long): String {
    return when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> "${size / 1024} KB"
        size < 1024 * 1024 * 1024 -> "${size / (1024 * 1024)} MB"
        else -> "${size / (1024 * 1024 * 1024)} GB"
    }
}

@Composable
private fun DocumentInfoRow(label: String, value: String, isFileSize: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        if (isFileSize) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(4.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DocumentActions(onDownload: () -> Unit, onRemove: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ActionIcon(
            icon = MifosIcons.Download,
            contentDescription = "Download",
            color = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            onClick = onDownload,
        )

        ActionIcon(
            icon = MifosIcons.Delete,
            contentDescription = "Remove",
            color = MaterialTheme.colorScheme.error,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            onClick = onRemove,
        )
    }
}

@Composable
private fun ActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    color: Color,
    containerColor: Color,
    onClick: () -> Unit,
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = color,
        modifier = Modifier
            .size(32.dp)
            .background(
                color = containerColor,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(4.dp)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun FilePickerComponent(
    modifier: Modifier = Modifier,
    onChooseDocument: (PlatformFile) -> Unit,
    contentDescription: String,
) {
    val viewModel = koinViewModel<KYCLevel2ViewModel>()
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    val imageData = remember { derivedStateOf { state.file } }
    val imageBytes = remember(imageData.value) { mutableStateOf<ByteArray?>(null) }

    LaunchedEffect(imageData.value) {
        imageBytes.value = imageData.value?.let { readFileBytes(it) }
    }

    val filePicker = rememberFilePickerLauncher(mode = PickerMode.Single) { file ->
        file?.let { onChooseDocument(it) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedCard(
            modifier = modifier.fillMaxWidth().height(200.dp),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent),
            onClick = filePicker::launch,
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                key(imageBytes.value) {
                    DisplayFilePreview(
                        imageBytes = imageBytes.value,
                        contentDescription = contentDescription,
                    )
                }
            }
        }
    }
}

@Composable
private fun DisplayFilePreview(
    imageBytes: ByteArray?,
    contentDescription: String,
) {
    val context = LocalPlatformContext.current

    if (imageBytes == null) {
        AvatarBox(icon = MifosIcons.Add, size = 120)
        return
    }

    SubcomposeAsyncImage(
        model = imageBytes,
        imageLoader = ImageLoader(context),
        contentScale = ContentScale.Fit,
        contentDescription = contentDescription,
    ) {
        when (painter.state.collectAsState().value) {
            is AsyncImagePainter.State.Empty -> {
                AvatarBox(icon = MifosIcons.Add, size = 120)
            }
            is AsyncImagePainter.State.Error -> {
                Text(text = "Unsupported Media Type for Preview")
            }
            is AsyncImagePainter.State.Loading -> {
                MifosLoadingWheel(contentDesc = "Loading Image")
            }
            is AsyncImagePainter.State.Success -> {
                SubcomposeAsyncImageContent(contentScale = ContentScale.Fit)
            }
        }
    }
}

// Helper function to read file bytes
private suspend fun readFileBytes(file: PlatformFile): ByteArray {
    return if (file.supportsStreams()) {
        val size = file.getSize()
        if (size != null && size > 0L) {
            val buffer = ByteArray(size.toInt())
            val tmpBuffer = ByteArray(1000)
            var totalBytesRead = 0
            file.getStream().use {
                while (it.hasBytesAvailable()) {
                    val numRead = it.readInto(tmpBuffer, 1000)
                    tmpBuffer.copyInto(
                        buffer,
                        destinationOffset = totalBytesRead,
                        endIndex = numRead,
                    )
                    totalBytesRead += numRead
                }
            }
            buffer
        } else {
            file.readBytes()
        }
    } else {
        file.readBytes()
    }
}

@Composable
private fun SignaturePicker(
    modifier: Modifier = Modifier,
    onChooseDocument: (PlatformFile) -> Unit,
) {
    FilePickerComponent(
        modifier = modifier,
        onChooseDocument = onChooseDocument,
        contentDescription = "Uploaded Signature Image",
    )
}

@Composable
private fun DocumentPicker(
    modifier: Modifier = Modifier,
    onChooseDocument: (PlatformFile) -> Unit,
) {
    FilePickerComponent(
        modifier = modifier,
        onChooseDocument = onChooseDocument,
        contentDescription = "Uploaded Image",
    )
}

@Composable
private fun KycLevel2Dialogs(
    dialogState: KycLevel2State.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        is KycLevel2State.DialogState.Error -> MifosBasicDialog(
            visibilityState = BasicDialogState.Shown(
                message = dialogState.message,
            ),
            onDismissRequest = onDismissRequest,
        )

        is KycLevel2State.DialogState.Loading -> MifosLoadingDialog(
            visibilityState = LoadingDialogState.Shown,
        )

        is KycLevel2State.DialogState.DeleteConfirmation -> DeleteConfirmationDialog(
            onDismissRequest,
        )

        null -> Unit
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KYCLevel2ViewModel = koinViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()

    MifosBasicDialog(
        visibilityState = BasicDialogState.Shown(
            title = "Delete Document",
            message = "Are you sure you want to delete this document: ${state.documentToDelete?.fileName ?: "Unknown"}?",
        ),
        onConfirm = {
            viewModel.trySendAction(KycLevel2Action.ConfirmDeleteDocument)
        },
        onDismissRequest = {
            viewModel.trySendAction(KycLevel2Action.CancelDeleteDocument)
        },
    )
}

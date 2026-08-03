package com.metagridrpt.savmoney.feature.kyc

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.IgnoredOnParcel
import com.metagridrpt.savmoney.core.common.Parcelable
import com.metagridrpt.savmoney.core.common.Parcelize
import com.metagridrpt.savmoney.core.data.repository.DocumentRepository
import com.metagridrpt.savmoney.core.data.repository.KycLevelRepository
import com.metagridrpt.savmoney.core.data.util.Constants
import com.metagridrpt.savmoney.core.datastore.UserPreferencesRepository
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel2Details
import com.metagridrpt.savmoney.core.network.model.entity.noncore.Document
import com.metagridrpt.savmoney.core.ui.utils.BaseViewModel
import com.metagridrpt.savmoney.feature.kyc.KycLevel2Action.Internal.HandleDocumentUploadResult
import com.metagridrpt.savmoney.feature.kyc.KycLevel2Action.Internal.HandleFetchDocumentsResult
import com.metagridrpt.savmoney.feature.kyc.KycLevel2State.DialogState.Error
import io.github.vinceglb.filekit.core.FileKit
import io.github.vinceglb.filekit.core.PlatformFile
import io.github.vinceglb.filekit.core.baseName
import io.github.vinceglb.filekit.core.extension
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val KEY_STATE = "kyc_level_2_state"

internal class KYCLevel2ViewModel(
    private val repository: DocumentRepository,
    private val userRepository: UserPreferencesRepository,
    private val kycLevelRepository: KycLevelRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<KycLevel2State, KycLevel2Event, KycLevel2Action>(
    initialState = savedStateHandle[KEY_STATE] ?: run {
        val clientId = requireNotNull(userRepository.clientId.value)
        KycLevel2State(entityId = clientId)
    },
) {

    init {
        stateFlow
            .onEach { savedStateHandle[KEY_STATE] = it }
            .launchIn(viewModelScope)
        fetchDocuments()
    }

    override fun handleAction(action: KycLevel2Action) {
        when (action) {
            is KycLevel2Action.FileChanged -> handleFileChanged(action)
            is KycLevel2Action.NameChanged -> handleNameChanged(action)
            is KycLevel2Action.DescriptionChanged -> handleDescriptionChanged(action)
            is KycLevel2Action.DownloadDocument -> handleDownloadDocument(action)
            KycLevel2Action.NavigateBack -> sendEvent(KycLevel2Event.OnNavigateBack)
            KycLevel2Action.DismissDialog -> dismissDialog()
            KycLevel2Action.SubmitClicked -> initiateUploadDocument()
            is KycLevel2Action.DeleteDocument -> deleteDocument(action.document)
            is HandleDocumentUploadResult -> handleDocumentUploadResult(action)
            is HandleFetchDocumentsResult -> handleFetchDocumentsResult(action)
            is KycLevel2Action.Internal.HandleDocumentDeleteResult -> handleDocumentDeleteResult(
                action,
            )

            KycLevel2Action.ConfirmDeleteDocument -> confirmDeleteDocument()
            KycLevel2Action.CancelDeleteDocument -> cancelDeleteDocument()
            is KycLevel2Action.SetIsSignature -> handleSetIsSignature(action)
            is KycLevel2Action.ClearUploadData -> handleClearUploadData(action)
        }
    }

    private fun handleFileChanged(action: KycLevel2Action.FileChanged) {
        mutableStateFlow.update {
            it.copy(
                file = action.file,
                name = action.file.baseName,
                extension = action.file.extension,
            )
        }
    }

    private fun handleNameChanged(action: KycLevel2Action.NameChanged) {
        mutableStateFlow.update {
            it.copy(name = action.name)
        }
    }

    private fun handleDescriptionChanged(action: KycLevel2Action.DescriptionChanged) {
        mutableStateFlow.update {
            it.copy(description = action.desc)
        }
    }

    private fun handleDownloadDocument(action: KycLevel2Action.DownloadDocument) {
        viewModelScope.launch {
            mutableStateFlow.update {
                it.copy(dialogState = KycLevel2State.DialogState.Loading)
            }

            try {
                val result = repository.downloadDocument(
                    entityType = state.entityType,
                    entityId = state.entityId.toInt(),
                    documentId = action.document.id,
                )

                result.collect { dataState ->
                    when (dataState) {
                        is DataState.Loading -> {
                            mutableStateFlow.update {
                                it.copy(dialogState = KycLevel2State.DialogState.Loading)
                            }
                        }

                        is DataState.Success -> {
                            // Save the downloaded file to local storage
                            try {
                                val fileName =
                                    action.document.fileName ?: "document_${action.document.id}"
                                saveDocumentToDevice(dataState.data, fileName)
                                mutableStateFlow.update {
                                    it.copy(dialogState = null)
                                }
                            } catch (e: Exception) {
                                sendEvent(KycLevel2Event.ShowToast("Error saving to device: ${e.message}"))
                                mutableStateFlow.update {
                                    it.copy(dialogState = null)
                                }
                            }
                        }

                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(
                                    dialogState = Error(
                                        dataState.exception.message
                                            ?: "Failed to download document",
                                    ),
                                )
                            }
                            sendEvent(
                                KycLevel2Event.ShowToast(
                                    "Failed to download document: ${dataState.exception.message}",
                                ),
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = Error(
                            e.message ?: "Failed to download document",
                        ),
                    )
                }
                sendEvent(KycLevel2Event.ShowToast("Error: ${e.message}"))
            }
        }
    }

    private fun saveDocumentToDevice(data: ByteArray, fileName: String) {
        viewModelScope.launch {
            try {
                // Use FileKit to save the document to device storage
                FileKit.saveFile(
                    bytes = data,
                    baseName = fileName.substringBeforeLast("."),
                    extension = fileName.substringAfterLast(".", ""),
                )
                sendEvent(KycLevel2Event.ShowToast("Document saved to device as: $fileName"))
            } catch (e: Exception) {
                sendEvent(KycLevel2Event.ShowToast("Error saving file: ${e.message}"))
            }
        }
    }

    private fun dismissDialog() {
        mutableStateFlow.update {
            it.copy(dialogState = null, documentToDelete = null)
        }
    }

    private fun initiateUploadDocument() = when {
        state.file == null -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("Upload an image or pdf"))
            }
        }

        state.name.isEmpty() -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("Name is required"))
            }
        }

        state.description.isEmpty() -> {
            mutableStateFlow.update {
                it.copy(dialogState = Error("Description is required"))
            }
        }

        else -> uploadDocument()
    }

    private fun uploadDocument() {
        mutableStateFlow.update {
            it.copy(dialogState = KycLevel2State.DialogState.Loading)
        }

        viewModelScope.launch {
            val file = state.file?.let { file ->
                if (file.supportsStreams()) {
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

            file?.let {
                val result = repository.createDocument(
                    entityType = state.entityType,
                    entityId = state.entityId,
                    name = state.fileName,
                    description = state.description,
                    file = it,
                )

                sendAction(HandleDocumentUploadResult(result))
            }
        }
    }

    private fun fetchDocuments() {
        viewModelScope.launch {
            mutableStateFlow.update {
                it.copy(isLoadingDocuments = true)
            }

            try {
                val result = repository.getDocuments(
                    entityType = state.entityType,
                    entityId = state.entityId,
                )

                result.collect { dataState ->
                    sendAction(HandleFetchDocumentsResult(dataState))
                }
            } catch (e: Exception) {
                sendAction(HandleFetchDocumentsResult(DataState.Error(e)))
            }
        }
    }

    // region HandleDocumentUploadResult
    /**
     * API call to upload document fails with the following error:
     * Unable to create parent directories
     * of /.fineract/VENUS/documents/clients/2/iwqyn/abc.png
     * This is a server side error, the client side code is correct.
     */
    private fun handleDocumentUploadResult(action: HandleDocumentUploadResult) {
        when (action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = KycLevel2State.DialogState.Loading)
                }
            }

            is DataState.Error -> {
                val message = action.result.exception.message ?: "Unknown error occurred"
                mutableStateFlow.update {
                    it.copy(dialogState = Error(message))
                }
            }

            is DataState.Success -> {
                val data = action.result.data
                runCatching {
                    val jsonObject = Json.parseToJsonElement(data).jsonObject
                    val errorMessage = jsonObject["errors"]
                        ?.jsonArray
                        ?.firstOrNull()
                        ?.jsonObject
                        ?.get("developerMessage")
                        ?.jsonPrimitive
                        ?.content

                    if (errorMessage?.contains("Cannot upload more than 4 documents") == true) {
                        mutableStateFlow.update { it.copy(dialogState = Error("Cannot upload more than 4 documents")) }
                    } else {
                        proceedWithKycUpdate("Document Uploaded Successfully")
                    }
                }.getOrElse {
                    proceedWithKycUpdate(data)
                }
            }
        }
    }

    private fun proceedWithKycUpdate(message: String) {
        viewModelScope.launch {
            mutableStateFlow.update {
                it.copy(dialogState = KycLevel2State.DialogState.Loading)
            }

            try {
                kycLevelRepository.updateKYCLevel2Details(
                    clientId = state.entityId,
                    kycLevel1Details = KYCLevel2Details("KYC_LEVEL_2"),
                )
                // Save isSignature value before resetting
                val wasSignature = state.isSignature

                // Clear form fields and refresh documents
                mutableStateFlow.update {
                    it.copy(
                        dialogState = null,
                        file = null,
                        name = "",
                        description = "",
                        // Reset isSignature flag after upload
                        isSignature = false,
                    )
                }
                // Refresh the documents list
                fetchDocuments()
                val successMessage = if (wasSignature) {
                    "Signature uploaded successfully"
                } else {
                    "Document uploaded successfully"
                }
                sendEvent(KycLevel2Event.ShowToast(successMessage))
                // sendEvent(KycLevel2Event.OnNavigateToLevel3)
            } catch (e: Exception) {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = Error(
                            e.message ?: "Failed to update KYC level",
                        ),
                    )
                }
            }
        }
    }

    // region HandleFetchDocumentsResult
    private fun handleFetchDocumentsResult(action: HandleFetchDocumentsResult) {
        when (val result = action.documentResult) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(isLoadingDocuments = true)
                }
            }

            is DataState.Error -> {
                mutableStateFlow.update {
                    it.copy(
                        isLoadingDocuments = false,
                        documents = emptyList(),
                        error = result.exception.message ?: "Failed to load documents",
                    )
                }
                sendEvent(KycLevel2Event.ShowToast("Failed to load documents"))
            }

            is DataState.Success -> {
                mutableStateFlow.update {
                    it.copy(
                        isLoadingDocuments = false,
                        documents = result.data,
                        error = null,
                    )
                }
                sendEvent(KycLevel2Event.ShowToast("Documents loaded successfully"))
            }
        }
    }

    // Delete document implementation
    private fun deleteDocument(document: Document) {
        mutableStateFlow.update {
            it.copy(
                dialogState = KycLevel2State.DialogState.DeleteConfirmation,
                documentToDelete = document,
            )
        }
    }

    private fun confirmDeleteDocument() {
        state.documentToDelete?.let { document ->
            mutableStateFlow.update {
                it.copy(dialogState = KycLevel2State.DialogState.Loading)
            }

            viewModelScope.launch {
                try {
                    document.id.let { docId ->
                        val result = repository.deleteDocument(
                            entityType = state.entityType,
                            entityId = state.entityId.toInt(),
                            documentId = docId,
                        )

                        result.collect { dataState ->
                            sendAction(
                                KycLevel2Action.Internal.HandleDocumentDeleteResult(
                                    dataState,
                                    docId,
                                ),
                            )
                        }
                    }
                } catch (e: Exception) {
                    sendAction(
                        KycLevel2Action.Internal.HandleDocumentDeleteResult(
                            DataState.Error(e),
                            -1,
                        ),
                    )
                }
            }
        }
    }

    private fun cancelDeleteDocument() {
        mutableStateFlow.update {
            it.copy(dialogState = null, documentToDelete = null)
        }
    }

    private fun handleDocumentDeleteResult(action: KycLevel2Action.Internal.HandleDocumentDeleteResult) {
        when (val result = action.result) {
            is DataState.Loading -> {
                mutableStateFlow.update {
                    it.copy(dialogState = KycLevel2State.DialogState.Loading)
                }
            }

            is DataState.Error -> {
                val message = result.exception.message ?: "Failed to delete document"
                mutableStateFlow.update {
                    it.copy(dialogState = Error(message))
                }
                sendEvent(KycLevel2Event.ShowToast("Error: $message"))
            }

            is DataState.Success -> {
                // Remove the deleted document from the state
                mutableStateFlow.update { currentState ->
                    val updatedDocuments = currentState.documents.filter {
                        it.id != action.documentId
                    }
                    currentState.copy(
                        dialogState = null,
                        documents = updatedDocuments,
                    )
                }
                sendEvent(KycLevel2Event.ShowToast("Document deleted successfully"))
            }
        }
    }

    private fun handleSetIsSignature(action: KycLevel2Action.SetIsSignature) {
        mutableStateFlow.update {
            it.copy(isSignature = action.isSignature)
        }
    }

    private fun handleClearUploadData(action: KycLevel2Action.ClearUploadData) {
        mutableStateFlow.update {
            it.copy(
                file = null,
                name = "",
                description = "",
            )
        }
    }
}

@Parcelize
internal data class KycLevel2State(
    val entityId: Long,
    val description: String = "",
    @IgnoredOnParcel
    val file: PlatformFile? = null,
    val name: String = "",
    val extension: String = "",
    val entityType: String = Constants.ENTITY_TYPE_CLIENTS,
    val dialogState: DialogState? = null,
    val isLoadingDocuments: Boolean = false,
    @IgnoredOnParcel
    val documents: List<Document> = emptyList(),
    val error: String? = null,
    @IgnoredOnParcel
    val documentToDelete: Document? = null,
    val isSignature: Boolean = false,
) : Parcelable {
    @IgnoredOnParcel
    val fileName = "$name.$extension"

    sealed interface DialogState : Parcelable {
        @Parcelize
        data object Loading : DialogState

        @Parcelize
        data class Error(val message: String) : DialogState

        @Parcelize
        data object DeleteConfirmation : DialogState
    }
}

internal sealed interface KycLevel2Event {
    data object OnNavigateBack : KycLevel2Event
    data object OnNavigateToLevel3 : KycLevel2Event
    data class ShowToast(val message: String) : KycLevel2Event
}

internal sealed interface KycLevel2Action {
    data class DescriptionChanged(val desc: String) : KycLevel2Action
    data class FileChanged(val file: PlatformFile) : KycLevel2Action
    data class NameChanged(val name: String) : KycLevel2Action
    data class DownloadDocument(val document: Document) : KycLevel2Action
    data object SubmitClicked : KycLevel2Action
    data class SetIsSignature(val isSignature: Boolean) : KycLevel2Action

    data object NavigateBack : KycLevel2Action
    data object DismissDialog : KycLevel2Action

    data class DeleteDocument(val document: Document) : KycLevel2Action
    data object ConfirmDeleteDocument : KycLevel2Action
    data object CancelDeleteDocument : KycLevel2Action
    data object ClearUploadData : KycLevel2Action

    sealed interface Internal : KycLevel2Action {
        data class HandleDocumentUploadResult(val result: DataState<String>) : Internal
        data class HandleFetchDocumentsResult(val documentResult: DataState<List<Document>>) :
            Internal

        data class HandleDocumentDeleteResult(val result: DataState<Unit>, val documentId: Int) :
            Internal
    }
}

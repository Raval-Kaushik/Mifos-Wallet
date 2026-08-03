package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.DocumentRepository
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.entity.noncore.Document
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.content.PartData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.io.encoding.ExperimentalEncodingApi

@OptIn(ExperimentalEncodingApi::class)
class DocumentRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : DocumentRepository {
    override suspend fun getDocuments(
        entityType: String,
        entityId: Long,
    ): Flow<DataState<List<Document>>> {
        return flow {
            emit(DataState.Loading)
            try {
                val documents = apiManager.documentApi.getDocuments(entityType, entityId)
                emit(DataState.Success(documents))
            } catch (e: Exception) {
                emit(DataState.Error(e))
            }
        }.flowOn(ioDispatcher)
    }

    override suspend fun createDocument(
        entityType: String,
        entityId: Int,
        name: String,
        description: String,
        fileName: PartData.FileItem,
    ): Flow<DataState<Unit>> {
        return apiManager.documentApi
            .createDocument(entityType, entityId, name, description, fileName)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun createDocument(
        entityType: String,
        entityId: Long,
        name: String,
        description: String,
        file: ByteArray,
    ): DataState<String> {
        return try {
            // Determine content type based on file extension
            val contentType = when {
                name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                name.endsWith(".jpg", ignoreCase = true) || name.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
                name.endsWith(".png", ignoreCase = true) -> "image/png"
                name.endsWith(".gif", ignoreCase = true) -> "image/gif"
                else -> "application/octet-stream" // Default binary content type
            }

            val formData = MultiPartFormDataContent(
                formData {
                    // File part with dynamic content type
                    append(
                        "file",
                        file,
                        Headers.build {
                            append(HttpHeaders.ContentType, contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$name\"")
                        },
                    )

                    // Name and description fields
                    append("name", name.substringBeforeLast('.', name))
                    append("description", description)
                },
            )

            try {
                val response = withContext(ioDispatcher) {
                    apiManager.documentApi.createDocumentFile(
                        entityType = entityType,
                        entityId = entityId,
                        file = formData,
                    )
                }

                DataState.Success(response)
            } catch (e: ClientRequestException) {
                DataState.Error(e)
            }
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun downloadDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
    ): Flow<DataState<ByteArray>> = flow {
        emit(DataState.Loading)
        try {
            val fileBytes =
                apiManager.documentApi.downloadDocument(entityType, entityId, documentId)
            emit(DataState.Success(fileBytes))
        } catch (e: Exception) {
            emit(DataState.Error(e))
        }
    }.flowOn(ioDispatcher)

    override suspend fun deleteDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
    ): Flow<DataState<Unit>> {
        return flow {
            emit(DataState.Loading)
            try {
                val documents =
                    apiManager.documentApi.removeDocument(entityType, entityId, documentId)
                emit(DataState.Success(documents))
            } catch (e: Exception) {
                emit(DataState.Error(e))
            }
        }.flowOn(ioDispatcher)
    }

    override suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        name: String,
        description: String,
        fileName: PartData.FileItem,
    ): Flow<DataState<Unit>> {
        return apiManager.documentApi
            .updateDocument(entityType, entityId, documentId, name, description, fileName)
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }
}

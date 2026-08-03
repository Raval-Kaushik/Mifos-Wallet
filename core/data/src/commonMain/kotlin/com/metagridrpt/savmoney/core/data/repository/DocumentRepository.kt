package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.network.model.entity.noncore.Document
import io.ktor.http.content.PartData
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    suspend fun getDocuments(
        entityType: String,
        entityId: Long,
    ): Flow<DataState<List<Document>>>

    suspend fun createDocument(
        entityType: String,
        entityId: Int,
        name: String,
        description: String,
        fileName: PartData.FileItem,
    ): Flow<DataState<Unit>>

    suspend fun createDocument(
        entityType: String,
        entityId: Long,
        name: String,
        description: String,
        file: ByteArray,
    ): DataState<String>

    suspend fun downloadDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
    ): Flow<DataState<ByteArray>>

    suspend fun deleteDocument(entityType: String, entityId: Int, documentId: Int): Flow<DataState<Unit>>

    suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        name: String,
        description: String,
        fileName: PartData.FileItem,
    ): Flow<DataState<Unit>>
}

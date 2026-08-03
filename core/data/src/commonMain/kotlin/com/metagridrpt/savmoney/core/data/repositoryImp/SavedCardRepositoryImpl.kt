package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.SavedCardRepository
import com.metagridrpt.savmoney.core.model.savedcards.CardPayload
import com.metagridrpt.savmoney.core.model.savedcards.SavedCard
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

class SavedCardRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : SavedCardRepository {
    override fun getSavedCards(clientId: Long): Flow<DataState<List<SavedCard>>> {
        return apiManager.savedCardApi
            .getSavedCards(clientId)
            .catch { DataState.Error(it, null) }
            .onStart { DataState.Loading }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override fun getSavedCard(clientId: Long, cardId: Long): Flow<DataState<SavedCard>> {
        return apiManager.savedCardApi
            .getSavedCard(clientId, cardId)
            .catch { DataState.Error(it, null) }
            .onStart { DataState.Loading }
            .map { it.first() }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun addSavedCard(clientId: Long, card: CardPayload): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savedCardApi.addSavedCard(clientId, card)
            }

            DataState.Success("Card added successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun deleteCard(clientId: Long, cardId: Long): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savedCardApi.deleteCard(clientId, cardId)
            }

            DataState.Success("Card deleted successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun updateCard(
        clientId: Long,
        cardId: Long,
        card: CardPayload,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savedCardApi.updateCard(clientId, cardId, card)
            }

            DataState.Success("Card updated successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }
}

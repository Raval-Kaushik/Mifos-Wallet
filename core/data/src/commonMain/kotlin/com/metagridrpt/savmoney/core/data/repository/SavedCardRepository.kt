package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.savedcards.CardPayload
import com.metagridrpt.savmoney.core.model.savedcards.SavedCard
import kotlinx.coroutines.flow.Flow

interface SavedCardRepository {
    fun getSavedCards(clientId: Long): Flow<DataState<List<SavedCard>>>

    fun getSavedCard(clientId: Long, cardId: Long): Flow<DataState<SavedCard>>

    suspend fun addSavedCard(clientId: Long, card: CardPayload): DataState<String>

    suspend fun deleteCard(clientId: Long, cardId: Long): DataState<String>

    suspend fun updateCard(clientId: Long, cardId: Long, card: CardPayload): DataState<String>
}

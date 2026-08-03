package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.savedcards.CardPayload
import com.metagridrpt.savmoney.core.model.savedcards.SavedCard
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.coroutines.flow.Flow

interface SavedCardService {

    @GET(ApiEndPoints.DATATABLES + "/saved_cards/{clientId}")
    fun getSavedCards(@Path("clientId") clientId: Long): Flow<List<SavedCard>>

    @GET(ApiEndPoints.DATATABLES + "/saved_cards/{clientId}/{cardId}")
    fun getSavedCard(
        @Path("clientId") clientId: Long,
        @Path("cardId") cardId: Long,
    ): Flow<List<SavedCard>>

    @POST(ApiEndPoints.DATATABLES + "/saved_cards/{clientId}")
    suspend fun addSavedCard(
        @Path("clientId") clientId: Long,
        @Body card: CardPayload,
    ): Unit

    @PUT(ApiEndPoints.DATATABLES + "/saved_cards/{clientId}/{cardId}")
    suspend fun updateCard(
        @Path("clientId") clientId: Long,
        @Path("cardId") cardId: Long,
        @Body card: CardPayload,
    ): Unit

    @DELETE(ApiEndPoints.DATATABLES + "/saved_cards/{clientId}/{cardId}")
    suspend fun deleteCard(
        @Path("clientId") clientId: Long,
        @Path("cardId") cardId: Long,
    ): Unit
}

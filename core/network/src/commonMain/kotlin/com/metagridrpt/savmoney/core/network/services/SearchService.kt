package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.entity.SearchedEntity
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query

interface SearchService {
    @GET(ApiEndPoints.SEARCH)
    suspend fun searchResources(
        @Query("query") query: String,
        @Query("resource") resources: String,
        @Query("exactMatch") exactMatch: Boolean,
    ): List<SearchedEntity>
}

package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.search.SearchResult

interface SearchRepository {
    suspend fun searchResources(
        query: String,
        resources: String,
        exactMatch: Boolean,
    ): DataState<List<SearchResult>>
}

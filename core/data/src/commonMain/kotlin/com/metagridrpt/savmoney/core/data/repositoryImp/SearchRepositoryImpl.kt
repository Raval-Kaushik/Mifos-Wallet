package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.mapper.toSearchResult
import com.metagridrpt.savmoney.core.data.repository.SearchRepository
import com.metagridrpt.savmoney.core.model.search.SearchResult
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SearchRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : SearchRepository {
    override suspend fun searchResources(
        query: String,
        resources: String,
        exactMatch: Boolean,
    ): DataState<List<SearchResult>> {
        return try {
            val result = withContext(ioDispatcher) {
                apiManager.searchApi.searchResources(query, resources, exactMatch)
            }

            DataState.Success(result.toSearchResult())
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

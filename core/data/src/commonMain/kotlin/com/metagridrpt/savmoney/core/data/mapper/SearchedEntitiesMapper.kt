package com.metagridrpt.savmoney.core.data.mapper

import com.metagridrpt.savmoney.core.model.search.SearchResult
import com.metagridrpt.savmoney.core.network.model.entity.SearchedEntity

fun SearchedEntity.toModel(): SearchResult {
    return SearchResult(
        entityId = entityId,
        entityAccountNo = entityAccountNo,
        entityName = entityName,
        entityType = entityType,
        parentId = parentId,
        parentName = parentName,
    )
}

fun List<SearchedEntity>.toSearchResult(): List<SearchResult> = map { it.toModel() }

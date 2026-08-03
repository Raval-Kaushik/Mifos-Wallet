package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.mapper.toModel
import com.metagridrpt.savmoney.core.data.repository.RunReportRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class RunReportRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : RunReportRepository {
    override suspend fun getTransactionReceipt(
        outputType: String,
        transactionId: String,
    ): Flow<DataState<Transaction>> {
        // Always use PDF as the output type for transaction receipts
        val type = "PDF"

        return apiManager.runReportApi
            .getTransactionReceipt(type, transactionId)
            .map { it.toModel() }
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }
}

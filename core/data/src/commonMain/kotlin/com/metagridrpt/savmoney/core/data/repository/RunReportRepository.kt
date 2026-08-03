package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import kotlinx.coroutines.flow.Flow

interface RunReportRepository {
    suspend fun getTransactionReceipt(
        outputType: String,
        transactionId: String,
    ): Flow<DataState<Transaction>>
}

package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionsEntity
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface RunReportService {
    @GET(ApiEndPoints.RUN_REPORT + "/Savings Transaction Receipt")
    suspend fun getTransactionReceipt(
        @Query("output-type") outputType: String,
        @Query("R_transactionId") transactionId: String,
    ): Flow<TransactionsEntity>
}

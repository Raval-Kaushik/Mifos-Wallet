package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.account.AccountTransferPayload
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.TransferDetail
import com.metagridrpt.savmoney.core.model.search.AccountResult
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface AccountTransfersService {

    @GET(ApiEndPoints.SAVINGS_ACCOUNTS + "/{accountId}/transactions/{transactionId}")
    fun getTransaction(
        @Path("accountId") clientId: Long,
        @Path("transactionId") transactionId: Long,
    ): Flow<TransactionsEntity>

    @GET(ApiEndPoints.ACCOUNT_TRANSFER + "/{transferId}")
    fun getAccountTransfer(@Path("transferId") transferId: Int): Flow<TransferDetail>

    @GET(ApiEndPoints.SEARCH)
    fun searchAccounts(
        @Query("query") query: String,
        @Query("resource") resource: String,
    ): Flow<List<AccountResult>>

    @POST(ApiEndPoints.ACCOUNT_TRANSFER)
    suspend fun makeTransfer(
        @Body payload: AccountTransferPayload,
    )
}

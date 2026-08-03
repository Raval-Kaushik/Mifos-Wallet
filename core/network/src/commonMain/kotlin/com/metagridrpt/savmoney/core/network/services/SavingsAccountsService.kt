package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.codes.CodeValue
import com.metagridrpt.savmoney.core.model.savingsaccount.BlockUnblockResponseEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.CreateNewSavingEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountTemplate
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.UpdateSavingAccountEntity
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface SavingsAccountsService {
    @GET(ApiEndPoints.SAVINGS_ACCOUNTS + "/{accountId}")
    fun getSavingsWithAssociations(
        @Path("accountId") accountId: Long,
        @Query("associations") associationType: String,
    ): Flow<SavingsWithAssociationsEntity>

    @GET(ApiEndPoints.SAVINGS_ACCOUNTS)
    suspend fun getSavingsAccounts(
        @Query("limit") limit: Int,
    ): Flow<Page<SavingsWithAssociationsEntity>>

    @POST(ApiEndPoints.SAVINGS_ACCOUNTS)
    suspend fun createSavingsAccount(@Body savingAccount: CreateNewSavingEntity)

    @POST(ApiEndPoints.SAVINGS_ACCOUNTS + "/{accountId}")
    suspend fun updateSavingsAccount(
        @Path("accountId") accountId: Long,
        @Body savingAccount: UpdateSavingAccountEntity,
    )

    @GET(ApiEndPoints.CODES + "/{codeId}/codevalues")
    suspend fun getCodeValues(
        @Path("codeId") codeId: Long,
    ): List<CodeValue>

    @POST(ApiEndPoints.SAVINGS_ACCOUNTS + "/{accountId}")
    suspend fun blockUnblockAccount(
        @Path("accountId") accountId: Long,
        @Query("command") command: String?,
        @Body requestBody: Map<String, Any>? = null,
    ): BlockUnblockResponseEntity

    @GET(
        ApiEndPoints.SAVINGS_ACCOUNTS + "/{accountId}/" + ApiEndPoints.TRANSACTIONS +
            "/{transactionId}",
    )
    suspend fun getSavingAccountTransaction(
        @Path("accountId") accountId: Long,
        @Path("transactionId") transactionId: Long,
    ): Flow<TransactionsEntity>

    @POST(
        ApiEndPoints.SAVINGS_ACCOUNTS +
            "/{accountId}/" + ApiEndPoints.TRANSACTIONS + "?command=deposit",
    )
    suspend fun payViaMobile(@Path("accountId") accountId: Long): Flow<TransactionsEntity>

    @GET(ApiEndPoints.SAVINGS_ACCOUNTS + "/template")
    fun getSavingAccountTemplate(@Query("clientId") clientId: Long): Flow<SavingAccountTemplate>
}

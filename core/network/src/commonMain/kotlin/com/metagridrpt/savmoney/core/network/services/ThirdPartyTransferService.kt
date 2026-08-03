package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.network.model.entity.TPTResponse
import com.metagridrpt.savmoney.core.network.model.entity.payload.TransferPayload
import com.metagridrpt.savmoney.core.network.model.entity.templates.account.AccountOptionsTemplate
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import kotlinx.coroutines.flow.Flow

interface ThirdPartyTransferService {
    @GET(ApiEndPoints.ACCOUNT_TRANSFER + "/template?type=tpt")
    suspend fun accountTransferTemplate(): Flow<AccountOptionsTemplate>

    @POST(ApiEndPoints.ACCOUNT_TRANSFER + "?type=tpt")
    suspend fun makeTransfer(@Body transferPayload: TransferPayload): Flow<TPTResponse>
}

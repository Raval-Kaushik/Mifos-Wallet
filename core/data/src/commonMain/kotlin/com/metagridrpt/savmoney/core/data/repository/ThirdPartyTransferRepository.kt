package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.network.model.entity.TPTResponse
import com.metagridrpt.savmoney.core.network.model.entity.payload.TransferPayload
import com.metagridrpt.savmoney.core.network.model.entity.templates.account.AccountOptionsTemplate
import kotlinx.coroutines.flow.Flow

interface ThirdPartyTransferRepository {
    suspend fun getTransferTemplate(): Flow<DataState<AccountOptionsTemplate>>

    suspend fun makeTransfer(payload: TransferPayload): Flow<DataState<TPTResponse>>
}

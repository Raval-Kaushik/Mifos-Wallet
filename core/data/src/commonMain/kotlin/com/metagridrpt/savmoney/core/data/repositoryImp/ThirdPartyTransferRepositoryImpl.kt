package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.ThirdPartyTransferRepository
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.entity.TPTResponse
import com.metagridrpt.savmoney.core.network.model.entity.payload.TransferPayload
import com.metagridrpt.savmoney.core.network.model.entity.templates.account.AccountOptionsTemplate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class ThirdPartyTransferRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : ThirdPartyTransferRepository {
    override suspend fun getTransferTemplate(): Flow<DataState<AccountOptionsTemplate>> {
        return apiManager.thirdPartyTransferApi
            .accountTransferTemplate()
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun makeTransfer(payload: TransferPayload): Flow<DataState<TPTResponse>> {
        return apiManager.thirdPartyTransferApi
            .makeTransfer(payload)
            .asDataStateFlow().flowOn(ioDispatcher)
    }
}

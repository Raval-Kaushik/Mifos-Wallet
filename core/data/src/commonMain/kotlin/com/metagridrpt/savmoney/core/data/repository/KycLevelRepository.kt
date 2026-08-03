package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel1Details
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel2Details
import kotlinx.coroutines.flow.Flow

interface KycLevelRepository {
    fun fetchKYCLevel1Details(clientId: Long): Flow<DataState<KYCLevel1Details?>>

    suspend fun addKYCLevel1Details(
        clientId: Long,
        kycLevel1Details: KYCLevel1Details,
    ): DataState<String>

    suspend fun updateKYCLevel1Details(
        clientId: Long,
        kycLevel1Details: KYCLevel1Details,
    ): DataState<String>

    suspend fun updateKYCLevel2Details(
        clientId: Long,
        kycLevel1Details: KYCLevel2Details,
    ): DataState<String>
}

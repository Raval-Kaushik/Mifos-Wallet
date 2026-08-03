package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.KycLevelRepository
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel1Details
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel2Details
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class KycLevelRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : KycLevelRepository {
    override fun fetchKYCLevel1Details(
        clientId: Long,
    ): Flow<DataState<KYCLevel1Details?>> {
        return apiManager.kycLevel1Api
            .fetchKYCLevel1Details(clientId)
            .catch { DataState.Error(it, null) }
            .map { it.firstOrNull() }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun addKYCLevel1Details(
        clientId: Long,
        kycLevel1Details: KYCLevel1Details,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.kycLevel1Api.addKYCLevel1Details(clientId, kycLevel1Details)
            }

            DataState.Success("KYC Level One details added successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateKYCLevel1Details(
        clientId: Long,
        kycLevel1Details: KYCLevel1Details,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.kycLevel1Api.updateKYCLevel1Details(clientId, kycLevel1Details)
            }

            DataState.Success("KYC Level One details added successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
    override suspend fun updateKYCLevel2Details(
        clientId: Long,
        kycLevel2Details: KYCLevel2Details,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.kycLevel1Api.updateKYCLevel2Details(clientId, kycLevel2Details)
            }

            DataState.Success("KYC Level One details added successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

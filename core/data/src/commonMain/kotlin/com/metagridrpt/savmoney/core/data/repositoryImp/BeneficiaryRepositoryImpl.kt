package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.BeneficiaryRepository
import com.metagridrpt.savmoney.core.model.beneficiary.Beneficiary
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryPayload
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryUpdatePayload
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.model.entity.templates.beneficiary.BeneficiaryTemplate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class BeneficiaryRepositoryImpl(
    private val apiManager: SelfServiceApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : BeneficiaryRepository {
    override suspend fun getBeneficiaryList(): Flow<DataState<List<Beneficiary>>> {
        return apiManager.beneficiaryApi.beneficiaryList().asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun getBeneficiaryTemplate(): Flow<DataState<BeneficiaryTemplate>> {
        return apiManager.beneficiaryApi.beneficiaryTemplate().asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun createBeneficiary(
        beneficiaryPayload: BeneficiaryPayload,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.beneficiaryApi.createBeneficiary(beneficiaryPayload)
            }

            DataState.Success("Beneficiary created successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateBeneficiary(
        beneficiaryId: Long,
        payload: BeneficiaryUpdatePayload,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.beneficiaryApi.updateBeneficiary(beneficiaryId, payload)
            }

            DataState.Success("Beneficiary updated successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun deleteBeneficiary(beneficiaryId: Long): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.beneficiaryApi.deleteBeneficiary(beneficiaryId)
            }

            DataState.Success("Beneficiary deleted successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

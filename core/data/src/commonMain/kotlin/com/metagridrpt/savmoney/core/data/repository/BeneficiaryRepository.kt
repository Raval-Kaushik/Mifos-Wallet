package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.beneficiary.Beneficiary
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryPayload
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryUpdatePayload
import com.metagridrpt.savmoney.core.network.model.entity.templates.beneficiary.BeneficiaryTemplate
import kotlinx.coroutines.flow.Flow

interface BeneficiaryRepository {
    suspend fun getBeneficiaryList(): Flow<DataState<List<Beneficiary>>>

    suspend fun getBeneficiaryTemplate(): Flow<DataState<BeneficiaryTemplate>>

    suspend fun createBeneficiary(beneficiaryPayload: BeneficiaryPayload): DataState<String>

    suspend fun updateBeneficiary(
        beneficiaryId: Long,
        payload: BeneficiaryUpdatePayload,
    ): DataState<String>

    suspend fun deleteBeneficiary(beneficiaryId: Long): DataState<String>
}

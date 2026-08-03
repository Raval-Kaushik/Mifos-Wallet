package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.StandingInstructionRepository
import com.metagridrpt.savmoney.core.model.standinginstruction.SITemplate
import com.metagridrpt.savmoney.core.model.standinginstruction.SIUpdatePayload
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstructionPayload
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class StandingInstructionRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : StandingInstructionRepository {
    override fun getStandingInstructionTemplate(
        fromOfficeId: Long,
        fromClientId: Long,
        fromAccountType: Long,
    ): Flow<DataState<SITemplate>> {
        return apiManager.standingInstructionApi
            .getStandingInstructionTemplate(fromOfficeId, fromClientId, fromAccountType)
            .catch { DataState.Error(it, null) }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override fun getAllStandingInstructions(
        clientId: Long,
    ): Flow<DataState<List<StandingInstruction>>> {
        return apiManager.standingInstructionApi
            .getAllStandingInstructions(clientId)
            .catch { DataState.Error(it, null) }
            .map { it.pageItems }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override fun getStandingInstruction(
        instructionId: Long,
    ): Flow<DataState<StandingInstruction>> {
        return apiManager.standingInstructionApi
            .getStandingInstruction(instructionId)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun createStandingInstruction(
        payload: StandingInstructionPayload,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.standingInstructionApi.createStandingInstruction(payload)
            }

            DataState.Success("Standing Instruction created successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun updateStandingInstruction(
        instructionId: Long,
        payload: SIUpdatePayload,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.standingInstructionApi.updateStandingInstruction(
                    instructionId = instructionId,
                    payload = payload,
                    command = "update",
                )
            }

            DataState.Success("Standing Instruction updated successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun deleteStandingInstruction(
        instructionId: Long,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.standingInstructionApi.deleteStandingInstruction(
                    instructionId = instructionId,
                    command = "delete",
                )
            }

            DataState.Success("Standing Instruction deleted successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }
}

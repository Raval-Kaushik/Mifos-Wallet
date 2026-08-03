package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.standinginstruction.SITemplate
import com.metagridrpt.savmoney.core.model.standinginstruction.SIUpdatePayload
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstructionPayload
import kotlinx.coroutines.flow.Flow

interface StandingInstructionRepository {
    fun getStandingInstructionTemplate(
        fromOfficeId: Long,
        fromClientId: Long,
        fromAccountType: Long,
    ): Flow<DataState<SITemplate>>

    fun getAllStandingInstructions(
        clientId: Long,
    ): Flow<DataState<List<StandingInstruction>>>

    fun getStandingInstruction(instructionId: Long): Flow<DataState<StandingInstruction>>

    suspend fun createStandingInstruction(
        payload: StandingInstructionPayload,
    ): DataState<String>

    suspend fun updateStandingInstruction(
        instructionId: Long,
        payload: SIUpdatePayload,
    ): DataState<String>

    suspend fun deleteStandingInstruction(instructionId: Long): DataState<String>
}

package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.standinginstruction.SITemplate
import com.metagridrpt.savmoney.core.model.standinginstruction.SIUpdatePayload
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstruction
import com.metagridrpt.savmoney.core.model.standinginstruction.StandingInstructionPayload
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.coroutines.flow.Flow

interface StandingInstructionService {

    @GET("${ApiEndPoints.STANDING_INSTRUCTION}/template")
    fun getStandingInstructionTemplate(
        @Query("fromOfficeId") fromOfficeId: Long,
        @Query("fromClientId") fromClientId: Long,
        @Query("fromAccountType") fromAccountType: Long,
    ): Flow<SITemplate>

    /**
     * @param clientId - passed as Query to limit the response to client specific response
     */
    @GET(ApiEndPoints.STANDING_INSTRUCTION)
    fun getAllStandingInstructions(
        @Query("clientId") clientId: Long,
    ): Flow<Page<StandingInstruction>>

    @GET("${ApiEndPoints.STANDING_INSTRUCTION}/{standingInstructionId}")
    fun getStandingInstruction(
        @Path("standingInstructionId")
        standingInstructionId: Long,
    ): Flow<StandingInstruction>

    @POST(ApiEndPoints.STANDING_INSTRUCTION)
    suspend fun createStandingInstruction(
        @Body payload: StandingInstructionPayload,
    )

    /**
     * @param command - if command is passed as "update" then the corresponding standing instruction
     * is updated. If passed as "delete" then the standing instruction is deleted.
     *
     * @param instructionId - unique id of the standing instruction on which the operation
     * will be performed.
     */
    @PUT("${ApiEndPoints.STANDING_INSTRUCTION}/{standingInstructionId}")
    suspend fun deleteStandingInstruction(
        @Path("standingInstructionId") instructionId: Long,
        @Query("command") command: String,
    )

    @PUT("${ApiEndPoints.STANDING_INSTRUCTION}/{standingInstructionId}")
    suspend fun updateStandingInstruction(
        @Path("standingInstructionId") instructionId: Long,
        @Body payload: SIUpdatePayload,
        @Query("command") command: String,
    )
}

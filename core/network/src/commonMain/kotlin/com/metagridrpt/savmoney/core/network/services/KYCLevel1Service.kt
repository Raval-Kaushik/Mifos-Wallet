package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.kyc.KYCLevel1Details
import com.metagridrpt.savmoney.core.model.kyc.KYCLevel2Details
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.coroutines.flow.Flow

interface KYCLevel1Service {

    @GET(ApiEndPoints.DATATABLES + "/kyc_level1_details/{clientId}")
    fun fetchKYCLevel1Details(@Path("clientId") clientId: Long): Flow<List<KYCLevel1Details>>

    @POST(ApiEndPoints.DATATABLES + "/kyc_level1_details/{clientId}")
    suspend fun addKYCLevel1Details(
        @Path("clientId") clientId: Long,
        @Body kycLevel1Details: KYCLevel1Details,
    ): Unit

    @PUT(ApiEndPoints.DATATABLES + "/kyc_level1_details/{clientId}/")
    suspend fun updateKYCLevel1Details(
        @Path("clientId") clientId: Long,
        @Body kycLevel1Details: KYCLevel1Details,
    ): Unit

    @PUT(ApiEndPoints.DATATABLES + "/kyc_level1_details/{clientId}/")
    suspend fun updateKYCLevel2Details(
        @Path("clientId") clientId: Long,
        @Body kycLevel1Details: KYCLevel2Details,
    ): Unit
}

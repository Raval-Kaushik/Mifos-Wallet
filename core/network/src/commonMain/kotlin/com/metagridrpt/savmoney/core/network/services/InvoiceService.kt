package com.metagridrpt.savmoney.core.network.services

import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.model.datatables.invoice.InvoiceEntity
import com.metagridrpt.savmoney.core.network.utils.ApiEndPoints
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.coroutines.flow.Flow

interface InvoiceService {
    @GET(ApiEndPoints.DATATABLES + "/invoice/{clientId}")
    fun getInvoices(@Path("clientId") clientId: Long): Flow<List<Invoice>>

    @GET(ApiEndPoints.DATATABLES + "/invoice/{clientId}/{id}")
    fun getInvoice(
        @Path("clientId") clientId: Long,
        @Path("id") invoiceId: Long,
    ): Flow<List<Invoice>>

    @POST(ApiEndPoints.DATATABLES + "/invoice/{clientId}")
    suspend fun addInvoice(
        @Path("clientId") clientId: Long,
        @Body invoice: InvoiceEntity,
    ): Unit

    @PUT(ApiEndPoints.DATATABLES + "/invoice/{clientId}/{invoiceId}")
    suspend fun updateInvoice(
        @Path("clientId") clientId: Long,
        @Path("invoiceId") invoiceId: Long,
        @Body invoice: InvoiceEntity,
    ): Unit

    @DELETE(ApiEndPoints.DATATABLES + "/invoice/{clientId}/{invoiceId}")
    suspend fun deleteInvoice(
        @Path("clientId") clientId: Long,
        @Path("invoiceId") invoiceId: Long,
    ): Unit
}

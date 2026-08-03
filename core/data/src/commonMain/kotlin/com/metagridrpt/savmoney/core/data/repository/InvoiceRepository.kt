package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.model.datatables.invoice.InvoiceEntity
import kotlinx.coroutines.flow.Flow

interface InvoiceRepository {
    fun getInvoice(clientId: Long, invoiceId: Long): Flow<DataState<Invoice>>

    fun getInvoices(clientId: Long): Flow<DataState<List<Invoice>>>

    suspend fun createInvoice(clientId: Long, invoice: InvoiceEntity): DataState<String>

    suspend fun updateInvoice(
        clientId: Long,
        invoiceId: Long,
        invoice: InvoiceEntity,
    ): DataState<String>

    suspend fun deleteInvoice(clientId: Long, invoiceId: Long): DataState<String>
}

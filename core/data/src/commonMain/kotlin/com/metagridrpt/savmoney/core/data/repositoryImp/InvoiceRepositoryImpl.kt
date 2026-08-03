package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.repository.InvoiceRepository
import com.metagridrpt.savmoney.core.model.datatables.invoice.Invoice
import com.metagridrpt.savmoney.core.model.datatables.invoice.InvoiceEntity
import com.metagridrpt.savmoney.core.network.FineractApiManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext

class InvoiceRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : InvoiceRepository {
    override fun getInvoice(clientId: Long, invoiceId: Long): Flow<DataState<Invoice>> {
        return apiManager.invoiceApi
            .getInvoice(clientId, invoiceId)
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .map { it.first() }
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }

    override fun getInvoices(clientId: Long): Flow<DataState<List<Invoice>>> {
        return apiManager.invoiceApi
            .getInvoices(clientId)
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }

    override suspend fun createInvoice(clientId: Long, invoice: InvoiceEntity): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.invoiceApi.addInvoice(clientId, invoice)
            }

            DataState.Success("Invoice created successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun updateInvoice(
        clientId: Long,
        invoiceId: Long,
        invoice: InvoiceEntity,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.invoiceApi.updateInvoice(clientId, invoiceId, invoice)
            }

            DataState.Success("Invoice updated successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }

    override suspend fun deleteInvoice(clientId: Long, invoiceId: Long): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.invoiceApi.deleteInvoice(clientId, invoiceId)
            }

            DataState.Success("Invoice deleted successfully")
        } catch (e: Exception) {
            DataState.Error(e, null)
        }
    }
}

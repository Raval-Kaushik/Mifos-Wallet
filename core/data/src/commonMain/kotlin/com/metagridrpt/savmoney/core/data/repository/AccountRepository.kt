package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.account.AccountTransferPayload
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.TransferDetail
import com.metagridrpt.savmoney.core.model.search.AccountResult
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun getTransaction(accountId: Long, transactionId: Long): Flow<DataState<Transaction>>

    fun getAccountTransfer(transferId: Long): Flow<DataState<TransferDetail>>

    fun searchAccounts(query: String): Flow<DataState<List<AccountResult>>>

    fun getSelfAccounts(clientId: Long): Flow<DataState<List<Account>>>

    suspend fun makeTransfer(payload: AccountTransferPayload): DataState<String>
}

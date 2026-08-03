package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.codes.CodeValue
import com.metagridrpt.savmoney.core.model.savingsaccount.CreateNewSavingEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountDetail
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountTemplate
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.UpdateSavingAccountEntity
import com.metagridrpt.savmoney.core.network.model.entity.Page
import kotlinx.coroutines.flow.Flow

interface SavingsAccountRepository {
    suspend fun getSavingsAccounts(limit: Int): Flow<DataState<Page<SavingsWithAssociationsEntity>>>

    suspend fun getSavingsWithAssociations(
        accountId: Long,
        associationType: String,
    ): Flow<DataState<SavingsWithAssociationsEntity>>

    fun getAccountDetail(accountId: Long): Flow<DataState<SavingAccountDetail>>

    suspend fun createSavingsAccount(savingAccount: CreateNewSavingEntity): DataState<String>

    suspend fun updateSavingsAccount(
        accountId: Long,
        savingAccount: UpdateSavingAccountEntity,
    ): DataState<String>

    suspend fun unblockAccount(
        accountId: Long,
    ): DataState<String>

    suspend fun blockAccount(
        accountId: Long,
        reasonId: Long? = null,
    ): DataState<String>

    suspend fun getSavingAccountTransaction(
        accountId: Long,
        transactionId: Long,
    ): Flow<DataState<Transaction>>

    suspend fun payViaMobile(accountId: Long): Flow<DataState<Transaction>>

    fun getSavingAccountTemplate(clientId: Long): Flow<DataState<SavingAccountTemplate>>

    suspend fun getCodeValues(codeId: Long): Flow<DataState<List<CodeValue>>>
}

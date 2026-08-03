package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.Constants
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.mapper.toModel
import com.metagridrpt.savmoney.core.data.mapper.toSavingDetail
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.model.codes.CodeValue
import com.metagridrpt.savmoney.core.model.savingsaccount.CreateNewSavingEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountDetail
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingAccountTemplate
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.model.savingsaccount.TransactionsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.UpdateSavingAccountEntity
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.model.entity.Page
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SavingsAccountRepositoryImpl(
    private val apiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : SavingsAccountRepository {
    override suspend fun getSavingsAccounts(
        limit: Int,
    ): Flow<DataState<Page<SavingsWithAssociationsEntity>>> {
        return apiManager.savingsAccountsApi
            .getSavingsAccounts(limit)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun getSavingsWithAssociations(
        accountId: Long,
        associationType: String,
    ): Flow<DataState<SavingsWithAssociationsEntity>> {
        return apiManager.savingsAccountsApi
            .getSavingsWithAssociations(accountId, associationType)
            .catch { DataState.Error(it, null) }
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }

    override fun getAccountDetail(accountId: Long): Flow<DataState<SavingAccountDetail>> {
        return apiManager.savingsAccountsApi
            .getSavingsWithAssociations(accountId, Constants.TRANSACTIONS)
            .catch { DataState.Error(it, null) }
            .map(SavingsWithAssociationsEntity::toSavingDetail)
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }

    override suspend fun createSavingsAccount(
        savingAccount: CreateNewSavingEntity,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savingsAccountsApi.createSavingsAccount(savingAccount)
            }

            DataState.Success("Savings Account Created Successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateSavingsAccount(
        accountId: Long,
        savingAccount: UpdateSavingAccountEntity,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savingsAccountsApi.updateSavingsAccount(accountId, savingAccount)
            }

            DataState.Success("Savings Account Updated Successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun unblockAccount(
        accountId: Long,
    ): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                apiManager.savingsAccountsApi.blockUnblockAccount(accountId, "unblock", null)
            }

            DataState.Success("Account unblocked successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun getCodeValues(
        codeId: Long,
    ): Flow<DataState<List<CodeValue>>> {
        return flow {
            emit(DataState.Loading)
            try {
                val codeValues = apiManager.savingsAccountsApi.getCodeValues(codeId)
                emit(DataState.Success(codeValues))
            } catch (e: Exception) {
                emit(DataState.Error(e))
            }
        }.flowOn(ioDispatcher)
    }

    override suspend fun blockAccount(accountId: Long, reasonId: Long?): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                val reasonMap = reasonId?.let { mapOf("reasonForBlock" to it) } ?: emptyMap()
                apiManager.savingsAccountsApi.blockUnblockAccount(accountId, "block", reasonMap)
            }

            DataState.Success("Account blocked successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun getSavingAccountTransaction(
        accountId: Long,
        transactionId: Long,
    ): Flow<DataState<Transaction>> {
        return apiManager.savingsAccountsApi
            .getSavingAccountTransaction(accountId, transactionId)
            .map(TransactionsEntity::toModel)
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }

    override suspend fun payViaMobile(accountId: Long): Flow<DataState<Transaction>> {
        return apiManager.savingsAccountsApi
            .payViaMobile(accountId)
            .map(TransactionsEntity::toModel)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override fun getSavingAccountTemplate(clientId: Long): Flow<DataState<SavingAccountTemplate>> {
        return apiManager.savingsAccountsApi
            .getSavingAccountTemplate(clientId)
            .catch { DataState.Error(it, null) }
            .asDataStateFlow()
            .flowOn(ioDispatcher)
    }
}

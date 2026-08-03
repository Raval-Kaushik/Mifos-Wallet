package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.common.combineResultsWith
import com.metagridrpt.savmoney.core.data.mapper.sortByDateDescending
import com.metagridrpt.savmoney.core.data.mapper.toAccount
import com.metagridrpt.savmoney.core.data.mapper.toModel
import com.metagridrpt.savmoney.core.data.mapper.toTransactionList
import com.metagridrpt.savmoney.core.data.repository.SelfServiceRepository
import com.metagridrpt.savmoney.core.data.util.Constants
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.account.AccountContent
import com.metagridrpt.savmoney.core.model.account.AccountsWithTransactions
import com.metagridrpt.savmoney.core.model.beneficiary.Beneficiary
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryPayload
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryUpdatePayload
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.model.entity.authentication.AuthenticationPayload
import com.metagridrpt.savmoney.core.network.model.entity.user.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class SelfServiceRepositoryImpl(
    private val apiManager: SelfServiceApiManager,
    private val dispatcher: CoroutineDispatcher,
) : SelfServiceRepository {
    override suspend fun loginSelf(payload: AuthenticationPayload): DataState<User> {
        return try {
            val result = apiManager.authenticationApi.authenticate(payload)

            DataState.Success(result)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override fun getSelfClientDetails(clientId: Long): Flow<DataState<Client>> {
        return apiManager.clientsApi
            .getClient(clientId)
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .map { it.toModel() }
            .asDataStateFlow().flowOn(dispatcher)
    }

    override suspend fun getSelfClientDetails(): Flow<DataState<Page<Client>>> {
        return apiManager.clientsApi.clients().map { it.toModel() }.asDataStateFlow()
            .flowOn(dispatcher)
    }

    override fun getSelfAccountTransactions(
        accountId: Long,
    ): Flow<List<Transaction>> {
        return apiManager.savingAccountsListApi
            .getSavingsWithAssociations(accountId, Constants.TRANSACTIONS)
            .map { it.toTransactionList() }
            .flowOn(dispatcher)
    }

    override suspend fun getSelfAccountTransactionFromId(
        accountId: Long,
        transactionId: Long,
    ): DataState<Flow<Transaction>> {
        return try {
            val result = withContext(dispatcher) {
                apiManager.savingAccountsListApi.getSavingAccountTransaction(
                    accountId,
                    transactionId,
                )
            }

            DataState.Success(result.map { it.toModel() })
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override fun getSelfAccounts(clientId: Long): Flow<DataState<List<Account>>> {
        return apiManager.clientsApi
            .getAccounts(clientId, Constants.SAVINGS)
            .map { it.toAccount() }
            .asDataStateFlow().flowOn(dispatcher)
    }

    override fun getAccountAndBeneficiaryList(clientId: Long): Flow<DataState<AccountContent>> {
        val accountList = apiManager.clientsApi
            .getAccounts(clientId, Constants.SAVINGS)
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .map { DataState.Success(it.toAccount()) }
            .flowOn(dispatcher)

        val beneficiaryList = apiManager.beneficiaryApi
            .beneficiaryList()
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .map { DataState.Success(it) }
            .flowOn(dispatcher)

        return accountList.zip(beneficiaryList) { accounts, beneficiaries ->
            accounts.combineResultsWith(beneficiaries) { accData, bccData ->
                AccountContent(accData, bccData)
            }
        }.flowOn(dispatcher)
    }

    // TODO:: Optimize below functions
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getActiveAccountsWithTransactions(
        clientId: Long,
        limit: Int,
    ): Flow<DataState<AccountsWithTransactions>> {
        val accounts = apiManager.clientsApi
            .getAccounts(clientId, Constants.SAVINGS)
            .map { entity -> entity.savingsAccounts.filter { it.status.active } }
            .map { it.toAccount() }
            .flowOn(dispatcher)

        val transactions = accounts
            .map { list -> list.map { it.id } }
            .flatMapLatest {
                getTransactions(it, limit)
            }

        return accounts.combine(transactions) { accountList, transaction ->
            AccountsWithTransactions(accountList, transaction)
        }.map { DataState.Success(it) }.flowOn(dispatcher)
    }

    override fun getTransactions(accountId: List<Long>, limit: Int?): Flow<List<Transaction>> {
        return accountId.asFlow().flatMapMerge { clientId ->
            getSelfAccountTransactions(clientId)
        }.scan(emptyList()) { acc, transactions ->
            acc + transactions.sortByDateDescending().let { sortedList ->
                limit?.let { sortedList.take(it) } ?: sortedList
            }
        }
    }

    override fun getAccountsTransactions(
        clientId: Long,
    ): Flow<DataState<List<Transaction>>> {
        return apiManager.clientsApi
            .getAccounts(clientId, Constants.SAVINGS)
            .onStart { DataState.Loading }
            .catch { DataState.Error(it, null) }
            .map { it.toAccount() }
            .map { list -> list.filter { it.status.active } }
            .map { list -> list.map { it.id } }
            .flatMapLatest {
                getTransactions(accountId = it, null)
            }.map { transactions ->
                DataState.Success(transactions.sortByDateDescending())
            }
            .flowOn(dispatcher)
    }

    override fun getBeneficiaryList(): Flow<DataState<List<Beneficiary>>> {
        return apiManager.beneficiaryApi.beneficiaryList().asDataStateFlow().flowOn(dispatcher)
    }

    override suspend fun createBeneficiary(
        beneficiaryPayload: BeneficiaryPayload,
    ): DataState<String> {
        return try {
            withContext(dispatcher) {
                apiManager.beneficiaryApi.createBeneficiary(beneficiaryPayload)
            }

            DataState.Success("Beneficiary created successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateBeneficiary(
        beneficiaryId: Long,
        payload: BeneficiaryUpdatePayload,
    ): DataState<String> {
        return try {
            withContext(dispatcher) {
                apiManager.beneficiaryApi.updateBeneficiary(beneficiaryId, payload)
            }

            DataState.Success("Beneficiary updated successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun deleteBeneficiary(beneficiaryId: Long): DataState<String> {
        return try {
            withContext(dispatcher) {
                apiManager.beneficiaryApi.deleteBeneficiary(beneficiaryId)
            }

            DataState.Success("Beneficiary deleted successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

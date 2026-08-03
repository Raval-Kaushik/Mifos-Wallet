package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.account.AccountContent
import com.metagridrpt.savmoney.core.model.account.AccountsWithTransactions
import com.metagridrpt.savmoney.core.model.beneficiary.Beneficiary
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryPayload
import com.metagridrpt.savmoney.core.model.beneficiary.BeneficiaryUpdatePayload
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.savingsaccount.Transaction
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.model.entity.authentication.AuthenticationPayload
import com.metagridrpt.savmoney.core.network.model.entity.user.User
import kotlinx.coroutines.flow.Flow

interface SelfServiceRepository {
    suspend fun loginSelf(payload: AuthenticationPayload): DataState<User>

    fun getSelfClientDetails(clientId: Long): Flow<DataState<Client>>

    suspend fun getSelfClientDetails(): Flow<DataState<Page<Client>>>

    fun getSelfAccountTransactions(
        accountId: Long,
    ): Flow<List<Transaction>>

    suspend fun getSelfAccountTransactionFromId(
        accountId: Long,
        transactionId: Long,
    ): DataState<Flow<Transaction>>

    fun getSelfAccounts(clientId: Long): Flow<DataState<List<Account>>>

    fun getBeneficiaryList(): Flow<DataState<List<Beneficiary>>>

    fun getActiveAccountsWithTransactions(
        clientId: Long,
        limit: Int,
    ): Flow<DataState<AccountsWithTransactions>>

    fun getAccountsTransactions(clientId: Long): Flow<DataState<List<Transaction>>>

    fun getTransactions(accountId: List<Long>, limit: Int?): Flow<List<Transaction>>

    fun getAccountAndBeneficiaryList(clientId: Long): Flow<DataState<AccountContent>>

    suspend fun createBeneficiary(beneficiaryPayload: BeneficiaryPayload): DataState<String>

    suspend fun updateBeneficiary(
        beneficiaryId: Long,
        payload: BeneficiaryUpdatePayload,
    ): DataState<String>

    suspend fun deleteBeneficiary(beneficiaryId: Long): DataState<String>
}

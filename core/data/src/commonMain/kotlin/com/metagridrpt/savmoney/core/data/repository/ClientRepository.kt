package com.metagridrpt.savmoney.core.data.repository

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.client.NewClient
import com.metagridrpt.savmoney.core.model.client.UpdatedClient
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.model.entity.client.ClientAccountsEntity
import kotlinx.coroutines.flow.Flow

interface ClientRepository {

    fun getClientInfo(clientId: Long): Flow<DataState<Client>>

    suspend fun getClients(): Flow<DataState<Page<Client>>>

    suspend fun getClient(clientId: Long): DataState<Client>

    suspend fun updateClient(clientId: Long, client: UpdatedClient): DataState<String>

    fun getClientImage(clientId: Long): Flow<DataState<String>>

    suspend fun updateClientImage(clientId: Long, image: String): DataState<String>

    suspend fun getClientAccounts(clientId: Long): Flow<DataState<ClientAccountsEntity>>

    suspend fun getAccounts(clientId: Long, accountType: String): Flow<DataState<List<Account>>>

    suspend fun createClient(newClient: NewClient): DataState<Int>

    suspend fun deleteClient(clientId: Int): DataState<Int>
}

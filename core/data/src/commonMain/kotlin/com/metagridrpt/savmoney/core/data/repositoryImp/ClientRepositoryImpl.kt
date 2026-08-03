package com.metagridrpt.savmoney.core.data.repositoryImp

import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.common.asDataStateFlow
import com.metagridrpt.savmoney.core.data.mapper.toAccount
import com.metagridrpt.savmoney.core.data.mapper.toEntity
import com.metagridrpt.savmoney.core.data.mapper.toModel
import com.metagridrpt.savmoney.core.data.repository.ClientRepository
import com.metagridrpt.savmoney.core.model.account.Account
import com.metagridrpt.savmoney.core.model.client.Client
import com.metagridrpt.savmoney.core.model.client.NewClient
import com.metagridrpt.savmoney.core.model.client.UpdatedClient
import com.metagridrpt.savmoney.core.network.FineractApiManager
import com.metagridrpt.savmoney.core.network.SelfServiceApiManager
import com.metagridrpt.savmoney.core.network.model.entity.Page
import com.metagridrpt.savmoney.core.network.model.entity.client.ClientAccountsEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ClientRepositoryImpl(
    private val apiManager: SelfServiceApiManager,
    private val fineractApiManager: FineractApiManager,
    private val ioDispatcher: CoroutineDispatcher,
) : ClientRepository {
    override suspend fun getClients(): Flow<DataState<Page<Client>>> {
        return apiManager.clientsApi.clients().map { it.toModel() }.asDataStateFlow().flowOn(ioDispatcher)
    }

    override fun getClientInfo(clientId: Long): Flow<DataState<Client>> {
        return fineractApiManager.clientsApi
            .getClient(clientId)
            .catch { DataState.Error(it, null) }
            .map { DataState.Success(it.toModel()) }
            .flowOn(ioDispatcher)
    }

    override suspend fun getClient(clientId: Long): DataState<Client> {
        return try {
            val result = fineractApiManager.clientsApi.getClientForId(clientId)
            DataState.Success(result.toModel())
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun updateClient(clientId: Long, client: UpdatedClient): DataState<String> {
        return try {
            withContext(ioDispatcher) {
                fineractApiManager.clientsApi.updateClient(clientId, client.toEntity())
            }

            DataState.Success("Client updated successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override fun getClientImage(clientId: Long): Flow<DataState<String>> {
        return fineractApiManager.clientsApi
            .getClientImage(clientId)
            .catch { DataState.Error(it, null) }
            .map { DataState.Success(it) }
    }

    override suspend fun updateClientImage(clientId: Long, image: String): DataState<String> {
        return try {
            // Detect MIME type based on the image content (check if it's PNG or JPEG)
            val mimeType = if (image.startsWith("/9j/")) {
                "jpeg" // JPEG images usually start with "/9j/"
            } else {
                "png" // Assume PNG if not JPEG
            }

            withContext(ioDispatcher) {
                fineractApiManager.clientsApi.updateClientImage(
                    clientId = clientId,
                    typedFile = "data:image/$mimeType;base64,$image",
                )
            }

            DataState.Success("Client image updated successfully")
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun getClientAccounts(clientId: Long): Flow<DataState<ClientAccountsEntity>> {
        return apiManager.clientsApi
            .getClientAccounts(clientId)
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun getAccounts(
        clientId: Long,
        accountType: String,
    ): Flow<DataState<List<Account>>> {
        return fineractApiManager.clientsApi
            .getAccounts(clientId, accountType)
            .map { it.toAccount() }
            .asDataStateFlow().flowOn(ioDispatcher)
    }

    override suspend fun createClient(newClient: NewClient): DataState<Int> {
        return try {
            val result = withContext(ioDispatcher) {
                fineractApiManager.clientsApi.createClient(newClient.toEntity())
            }

            DataState.Success(result.clientId)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }

    override suspend fun deleteClient(clientId: Int): DataState<Int> {
        return try {
            val result = withContext(ioDispatcher) {
                fineractApiManager.clientsApi.deleteClient(clientId)
            }

            DataState.Success(result.clientId)
        } catch (e: Exception) {
            DataState.Error(e)
        }
    }
}

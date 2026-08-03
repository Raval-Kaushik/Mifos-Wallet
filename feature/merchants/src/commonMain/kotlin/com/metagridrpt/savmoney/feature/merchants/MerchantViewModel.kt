package com.metagridrpt.savmoney.feature.merchants

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.metagridrpt.savmoney.core.common.DataState
import com.metagridrpt.savmoney.core.data.repository.SavingsAccountRepository
import com.metagridrpt.savmoney.core.model.savingsaccount.Currency
import com.metagridrpt.savmoney.core.model.savingsaccount.DepositType
import com.metagridrpt.savmoney.core.model.savingsaccount.InterestPeriod
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.Status
import com.metagridrpt.savmoney.core.model.savingsaccount.SubStatus
import com.metagridrpt.savmoney.core.model.savingsaccount.Summary
import com.metagridrpt.savmoney.core.model.savingsaccount.Timeline
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MerchantViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val savingsAccountRepository: SavingsAccountRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _merchantUiState = MutableStateFlow<MerchantUiState>(MerchantUiState.Loading)
    val merchantUiState: StateFlow<MerchantUiState> = _merchantUiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    init {
        useMockData()
        // Comment out the real implementation temporarily
        // loadMerchants()
    }

    private fun useMockData() {
        viewModelScope.launch {
            // Simulate loading for a moment
            _merchantUiState.value = MerchantUiState.Loading
            delay(500)

            // Create some sample merchant data
            val merchantsList = createMockMerchants()
            if (merchantsList.isEmpty()) {
                _merchantUiState.value = MerchantUiState.Empty
            } else {
                _merchantUiState.value = MerchantUiState.ShowMerchants(merchantsList)
            }
        }
    }

    private fun createMockMerchants(): List<SavingsWithAssociationsEntity> {
        println("Creating mock merchant data")
        return List(5) { index ->
            SavingsWithAssociationsEntity(
                id = (index + 1).toLong(),
                accountNo = "MERCH${10000 + index}",
                depositType = DepositType(id = 1, code = "deposit", value = "Deposit"),
                clientId = (100 + index).toLong(),
                clientName = "Merchant ${index + 1}",
                savingsProductId = 1L,
                savingsProductName = "Merchant Account",
                fieldOfficerId = 1L,
                status = Status(
                    id = 1,
                    code = "active",
                    value = "Active",
                    submittedAndPendingApproval = false,
                    approved = true,
                    rejected = false,
                    withdrawnByApplicant = false,
                    active = true,
                    closed = false,
                    prematureClosed = false,
                    transferInProgress = false,
                    transferOnHold = false,
                    matured = false,
                ),
                timeline = Timeline(),
                currency = Currency(
                    code = "USD",
                    name = "US Dollar",
                    decimalPlaces = 2,
                    inMultiplesOf = 1,
                    displaySymbol = "$",
                    nameCode = "USD",
                    displayLabel = "USD",
                ),
                nominalAnnualInterestRate = 0.0,
                withdrawalFeeForTransfers = false,
                allowOverdraft = false,
                enforceMinRequiredBalance = false,
                withHoldTax = false,
                lastActiveTransactionDate = listOf(2023, 1, 1),
                isDormancyTrackingActive = false,
                summary = Summary(
                    currency = Currency(
                        code = "USD",
                        name = "US Dollar",
                        decimalPlaces = 2,
                        inMultiplesOf = 1,
                        displaySymbol = "$",
                        nameCode = "USD",
                        displayLabel = "USD",
                    ),
                    totalDeposits = 1000.0,
                    totalWithdrawals = 200.0,
                    totalInterestPosted = 5.0,
                    accountBalance = 805.0,
                    totalOverdraftInterestDerived = 0,
                    interestNotPosted = 0.0,
                    availableBalance = 805.0,
                ),
                transactions = listOf(),
                subStatus = SubStatus(
                    id = 1,
                    code = "active",
                    value = "Active",
                    none = false,
                    inactive = false,
                    dormant = false,
                    escheat = false,
                    block = false,
                    blockCredit = false,
                    blockDebit = false,
                ),
                interestCompoundingPeriodType = InterestPeriod(),
                interestPostingPeriodType = InterestPeriod(),
                interestCalculationType = InterestPeriod(),
                interestCalculationDaysInYearType = InterestPeriod(),
                lienAllowed = false,
            )
        }
    }

    private fun loadMerchants() {
        viewModelScope.launch {
            _merchantUiState.value = MerchantUiState.Loading
            println("MerchantViewModel: Loading merchants...")
            try {
                savingsAccountRepository.getSavingsAccounts(100) // Adjust limit as needed
                    .collect { result ->
                        println("MerchantViewModel: Got result: $result")
                        when (result) {
                            is DataState.Success -> {
                                val merchants = result.data
                                println("MerchantViewModel: Success! Merchant page: $merchants")
                                val merchantsList = merchants.pageItems
                                println("MerchantViewModel: Merchant list size: ${merchantsList.size}")
                                if (merchantsList.isEmpty()) {
                                    println("MerchantViewModel: Empty merchant list")
                                    _merchantUiState.value = MerchantUiState.Empty
                                } else {
                                    println("MerchantViewModel: Found ${merchantsList.size} merchants")
                                    _merchantUiState.value =
                                        MerchantUiState.ShowMerchants(merchantsList)
                                }
                            }
                            is DataState.Error -> {
                                println("MerchantViewModel: Error: ${result.exception?.message}")
                                _merchantUiState.value = MerchantUiState.Error(
                                    result.exception?.message ?: "Unknown error"
                                )
                            }
                            is DataState.Loading -> {
                                println("MerchantViewModel: Still loading...")
                                // Already handling loading state at the beginning
                            }
                        }
                    }
            } catch (e: Exception) {
                println("MerchantViewModel: Exception: ${e.message}")
                e.printStackTrace()
                _merchantUiState.value = MerchantUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    val merchantsListUiState: StateFlow<MerchantUiState> = combine(
        _merchantUiState,
        searchQuery,
    ) { state, query ->
        when (state) {
            is MerchantUiState.ShowMerchants -> {
                val filteredMerchants = if (query.isEmpty()) {
                    state.merchants
                } else {
                    state.merchants.filter {
                        it.clientName.contains(query, ignoreCase = true) ||
                            it.accountNo.contains(query, ignoreCase = true)
                    }
                }
                MerchantUiState.ShowMerchants(filteredMerchants)
            }
            else -> state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MerchantUiState.Loading,
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadMerchants()
            delay(200)
            _isRefreshing.value = false
        }
    }
}

sealed class MerchantUiState {
    data object Loading : MerchantUiState()
    data object Empty : MerchantUiState()
    data class Error(val message: String) : MerchantUiState()
    data class ShowMerchants(val merchants: List<SavingsWithAssociationsEntity>) : MerchantUiState()
}

package com.metagridrpt.savmoney.feature.merchants.ui

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metagridrpt.savmoney.core.designsystem.component.MfLoadingWheel
import com.metagridrpt.savmoney.core.designsystem.component.MifosScaffold
import com.metagridrpt.savmoney.core.designsystem.component.rememberMifosPullToRefreshState
import com.metagridrpt.savmoney.core.designsystem.icon.MifosIcons
import com.metagridrpt.savmoney.core.designsystem.theme.MifosTheme
import com.metagridrpt.savmoney.core.model.savingsaccount.Currency
import com.metagridrpt.savmoney.core.model.savingsaccount.DepositType
import com.metagridrpt.savmoney.core.model.savingsaccount.InterestPeriod
import com.metagridrpt.savmoney.core.model.savingsaccount.SavingsWithAssociationsEntity
import com.metagridrpt.savmoney.core.model.savingsaccount.Status
import com.metagridrpt.savmoney.core.model.savingsaccount.SubStatus
import com.metagridrpt.savmoney.core.model.savingsaccount.Summary
import com.metagridrpt.savmoney.core.model.savingsaccount.Timeline
import com.metagridrpt.savmoney.core.ui.EmptyContentScreen
import com.metagridrpt.savmoney.feature.merchants.MerchantUiState
import com.metagridrpt.savmoney.feature.merchants.MerchantViewModel
import mobile_wallet.feature.merchants.generated.resources.Res
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_close
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_empty_no_merchants_subtitle
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_empty_no_merchants_title
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_error_oops
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_loading
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_search
import mobile_wallet.feature.merchants.generated.resources.feature_merchants_unexpected_error_subtitle
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MerchantScreen(
    modifier: Modifier = Modifier,
    navigateToMerchantTransfer: ((String, String, String) -> Unit)? = null,
    viewModel: MerchantViewModel = koinViewModel(),
) {
    val merchantUiState by viewModel.merchantUiState.collectAsStateWithLifecycle()
    val merchantsListUiState by viewModel.merchantsListUiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    println("MerchantScreen: merchant UI state = $merchantUiState")
    println("MerchantScreen: merchants list UI state = $merchantsListUiState")

    MerchantScreen(
        merchantUiState = merchantUiState,
        merchantListUiState = merchantsListUiState,
        isRefreshing = isRefreshing,
        updateQuery = viewModel::updateSearchQuery,
        onRefresh = viewModel::refresh,
        navigateToMerchantTransfer = navigateToMerchantTransfer,
        modifier = modifier,
    )
}

@Composable
@VisibleForTesting
internal fun MerchantScreen(
    merchantUiState: MerchantUiState,
    merchantListUiState: MerchantUiState,
    isRefreshing: Boolean,
    updateQuery: (String) -> Unit,
    onRefresh: () -> Unit,
    navigateToMerchantTransfer: ((String, String, String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val pullRefreshState = rememberMifosPullToRefreshState(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
    )

    MifosScaffold(
        modifier = modifier.fillMaxSize(),
        pullToRefreshState = pullRefreshState,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
            contentAlignment = Alignment.Center,
        ) {
            when (merchantUiState) {
                MerchantUiState.Empty -> {
                    EmptyContentScreen(
                        title = stringResource(Res.string.feature_merchants_empty_no_merchants_title),
                        subTitle = stringResource(Res.string.feature_merchants_empty_no_merchants_subtitle),
                        modifier = Modifier,
                        iconTint = MaterialTheme.colorScheme.primary,
                    )
                }

                is MerchantUiState.Error -> {
                    EmptyContentScreen(
                        title = stringResource(Res.string.feature_merchants_error_oops),
                        subTitle = stringResource(Res.string.feature_merchants_unexpected_error_subtitle),
                        modifier = Modifier,
                        iconTint = MaterialTheme.colorScheme.primary,
                    )
                }

                MerchantUiState.Loading -> {
                    MfLoadingWheel(
                        contentDesc = stringResource(Res.string.feature_merchants_loading),
                        backgroundColor = MaterialTheme.colorScheme.surface,
                    )
                }

                is MerchantUiState.ShowMerchants -> {
                    MerchantScreenContent(
                        merchantList = (merchantListUiState as MerchantUiState.ShowMerchants).merchants,
                        updateQuery = updateQuery,
                        navigateToMerchantTransfer = navigateToMerchantTransfer,
                        modifier = modifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun MerchantScreenContent(
    merchantList: List<SavingsWithAssociationsEntity>,
    updateQuery: (String) -> Unit,
    navigateToMerchantTransfer: ((String, String, String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val queryState = rememberSaveable { mutableStateOf("") }
    val query = queryState.value

    Box(modifier = modifier.fillMaxSize()) {
        Column {
            SearchBarScreen(
                query = query,
                onQueryChange = { q ->
                    queryState.value = q
                    updateQuery(q)
                },
                onSearch = {},
                onClearQuery = {
                    queryState.value = ""
                    updateQuery("")
                },
            )
            MerchantList(
                merchantList = merchantList,
                navigateToMerchantTransfer = navigateToMerchantTransfer,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun MerchantList(
    merchantList: List<SavingsWithAssociationsEntity>,
    navigateToMerchantTransfer: ((String, String, String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        items(merchantList.size) { index ->
            MerchantsItem(
                savingsWithAssociations = merchantList[index],
                onMerchantClicked = {
                    navigateToMerchantTransfer?.let {
                        it(
                            merchantList[index].accountNo,
                            merchantList[index].clientName,
                            merchantList[index].accountNo.toString(),
                        )
                    }
                },
                onMerchantLongPressed = {
                    clipboardManager.setText(AnnotatedString(it ?: ""))
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBarScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClearQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                expanded = false,
                onExpandedChange = {},
                enabled = true,
                placeholder = {
                    Text(text = stringResource(Res.string.feature_merchants_search))
                },
                leadingIcon = {
                    Icon(
                        imageVector = MifosIcons.Search,
                        contentDescription = stringResource(Res.string.feature_merchants_search),
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = onClearQuery,
                    ) {
                        Icon(
                            imageVector = MifosIcons.Close,
                            contentDescription = stringResource(Res.string.feature_merchants_close),
                        )
                    }
                },
                interactionSource = null,
            )
        },
        expanded = false,
        onExpandedChange = {},
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 16.dp),
        shape = SearchBarDefaults.inputFieldShape,
        colors = SearchBarDefaults.colors(),
        tonalElevation = SearchBarDefaults.TonalElevation,
        shadowElevation = SearchBarDefaults.ShadowElevation,
        windowInsets = SearchBarDefaults.windowInsets,
        content = {},
    )
}

@Preview
@Composable
private fun MerchantLoadingPreview() {
    MifosTheme {
        MerchantScreen(
            merchantUiState = MerchantUiState.Loading,
            merchantListUiState = MerchantUiState.ShowMerchants(sampleMerchantList),
            isRefreshing = false,
            updateQuery = {},
            onRefresh = {},
            navigateToMerchantTransfer = null,
            modifier = Modifier,
        )
    }
}

@Preview
@Composable
private fun MerchantListPreview() {
    MifosTheme {
        MerchantScreen(
            merchantUiState = MerchantUiState.ShowMerchants(sampleMerchantList),
            merchantListUiState = MerchantUiState.ShowMerchants(sampleMerchantList),
            isRefreshing = false,
            updateQuery = {},
            onRefresh = {},
            navigateToMerchantTransfer = null,
            modifier = Modifier,
        )
    }
}

@Preview
@Composable
private fun MerchantErrorPreview() {
    MifosTheme {
        MerchantScreen(
            merchantUiState = MerchantUiState.Error("Error Screen"),
            merchantListUiState = MerchantUiState.ShowMerchants(sampleMerchantList),
            isRefreshing = true,
            updateQuery = {},
            onRefresh = {},
            navigateToMerchantTransfer = null,
            modifier = Modifier,
        )
    }
}

@Preview
@Composable
private fun MerchantEmptyPreview() {
    MifosTheme {
        MerchantScreen(
            merchantUiState = MerchantUiState.Empty,
            merchantListUiState = MerchantUiState.Empty,
            isRefreshing = false,
            updateQuery = {},
            onRefresh = {},
            navigateToMerchantTransfer = null,
            modifier = Modifier,
        )
    }
}

@Preview
@Composable
private fun EmptyMerchantContentPreview() {
    MifosTheme {
        EmptyContentScreen(
            title = stringResource(Res.string.feature_merchants_empty_no_merchants_title),
            subTitle = stringResource(Res.string.feature_merchants_empty_no_merchants_subtitle),
            modifier = Modifier.fillMaxSize(),
            iconTint = MaterialTheme.colorScheme.primary,
        )
    }
}

val sampleMerchantList = List(10) {
    SavingsWithAssociationsEntity(
        id = 1L,
        accountNo = "123456789",
        depositType = DepositType(
            id = 9994,
            code = "iriure",
            value = "liber",
        ),
        clientId = 101,
        clientName = "Alice Bob",
        savingsProductId = 2001,
        savingsProductName = "Premium Savings Account",
        fieldOfficerId = 501,
        status = Status(
            id = 1403,
            code = "ornatus",
            value = "iaculis",
            submittedAndPendingApproval = false,
            approved = false,
            rejected = false,
            withdrawnByApplicant = false,
            active = false,
            closed = false,
            prematureClosed = false,
            transferInProgress = false,
            transferOnHold = false,
            matured = false,
        ),
        timeline = Timeline(
            submittedOnDate = listOf(),
            submittedByUsername = "Lemuel Solomon",
            submittedByFirstname = "Vivian Henson",
            submittedByLastname = "Amalia Booker",
            approvedOnDate = listOf(),
            approvedByUsername = "Helga Randall",
            approvedByFirstname = "Terri Ochoa",
            approvedByLastname = "Sheryl Cain",
            activatedOnDate = listOf(),
            activatedByUsername = "Lela Johnston",
            activatedByFirstname = "Raymundo Foley",
            activatedByLastname = "Deanne Sosa",
        ),
        currency = Currency(
            code = "USD",
            name = "Lessie Lindsey",
            decimalPlaces = 7322,
            inMultiplesOf = 5447,
            displaySymbol = "ut",
            nameCode = "Angelina Walls",
            displayLabel = "iisque",
        ),
        nominalAnnualInterestRate = 3.5,
        withdrawalFeeForTransfers = true,
        allowOverdraft = false,
        enforceMinRequiredBalance = false,
        withHoldTax = true,
        lastActiveTransactionDate = listOf(2024, 3, 24),
        summary = Summary(
            currency = Currency(
                code = "USD",
                name = "Kennith Gray",
                decimalPlaces = 6021,
                inMultiplesOf = 4636,
                displaySymbol = "efficiantur",
                nameCode = "Gerardo Deleon",
                displayLabel = "mollis",
            ),
            totalDeposits = 18.19,
            totalWithdrawals = 20.21,
            totalInterestPosted = 6052.0,
            accountBalance = 22.23,
            totalOverdraftInterestDerived = 2232,
            interestNotPosted = 5113.00,
            availableBalance = 24.25,
        ),
        transactions = listOf(),
        subStatus = SubStatus(
            id = 2838,
            code = "nobis",
            value = "mi",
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
        isDormancyTrackingActive = false,
    )
}

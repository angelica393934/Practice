package com.bsb.newmobile.transaction.presentation.virtualaccount.recent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCardListShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountStateView
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.components.VirtualAccountNewPaymentBar
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.components.VirtualAccountRecentTransactionsInfo
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.components.VirtualAccountTransactionItem
import com.bsb.newmobile.coreui.R as CoreUiR

private const val SHIMMER_ITEM_COUNT = 5

@Composable
fun VirtualAccountRecentTransactionsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToNewPayment: () -> Unit,
    onNavigateToReceipt: (VirtualAccountTransaction) -> Unit,
    viewModel: VirtualAccountRecentTransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToNewPayment by rememberUpdatedState(onNavigateToNewPayment)
    val currentOnNavigateToReceipt by rememberUpdatedState(onNavigateToReceipt)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountRecentTransactionsEffect.NavigateBack -> currentOnNavigateBack()
                VirtualAccountRecentTransactionsEffect.NavigateToNewPayment -> currentOnNavigateToNewPayment()
                is VirtualAccountRecentTransactionsEffect.NavigateToReceipt ->
                    currentOnNavigateToReceipt(effect.transaction)
            }
        }
    }

    VirtualAccountRecentTransactionsScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun VirtualAccountRecentTransactionsScreen(
    state: VirtualAccountRecentTransactionsState,
    onIntent: (VirtualAccountRecentTransactionsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_va_recent_transactions),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(VirtualAccountRecentTransactionsIntent.ClickBack) },
            )
        },
        bottomBar = {
            VirtualAccountNewPaymentBar(
                onClick = { onIntent(VirtualAccountRecentTransactionsIntent.ClickNewPayment) },
            )
        },
        containerColor = Color.White,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimension.SIZE_16),
        ) {
            when {
                state.isLoading -> VirtualAccountItemCardListShimmer(
                    itemCount = SHIMMER_ITEM_COUNT,
                    modifier = Modifier.padding(top = Dimension.SIZE_20),
                )

                state.isError -> VirtualAccountStateView(
                    title = stringResource(R.string.title_va_recent_transactions_failed),
                    subtitle = stringResource(R.string.desc_va_recent_transactions_failed),
                    buttonText = stringResource(CoreUiR.string.try_again_button),
                    onButtonClick = { onIntent(VirtualAccountRecentTransactionsIntent.LoadTransactions) },
                )

                state.isEmptyState -> VirtualAccountStateView(
                    title = stringResource(R.string.title_va_recent_transactions_empty),
                    subtitle = stringResource(R.string.desc_va_recent_transactions_empty),
                )

                else -> VirtualAccountTransactionList(
                    transactions = state.transactions,
                    onTransactionClick = {
                        onIntent(VirtualAccountRecentTransactionsIntent.ClickTransaction(it))
                    },
                )
            }
        }
    }
}

@Composable
private fun VirtualAccountTransactionList(
    transactions: List<VirtualAccountTransaction>,
    onTransactionClick: (VirtualAccountTransaction) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = Dimension.SIZE_20, bottom = Dimension.SIZE_24),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        item(key = INFO_ITEM_KEY) {
            VirtualAccountRecentTransactionsInfo(
                text = stringResource(R.string.info_va_recent_transactions),
                modifier = Modifier.padding(bottom = Dimension.SIZE_8),
            )
        }
        items(items = transactions, key = { it.transactionId }) { transaction ->
            VirtualAccountTransactionItem(
                transaction = transaction,
                onClick = { onTransactionClick(transaction) },
            )
        }
    }
}

private const val INFO_ITEM_KEY = "info"

private fun previewTransaction(
    index: Int,
    serviceName: String,
    vaNumber: String,
) = VirtualAccountTransaction(
    transactionId = "TRX-VA-$index",
    transactionStatus = "SUCCESS",
    transactionTime = "2026-12-08T02:30:12Z",
    serviceCode = "VA_$index",
    serviceName = serviceName,
    categoryName = "Pajak Daerah",
    logoUrl = "",
    vaNumber = vaNumber,
    prefixCode = vaNumber.take(5),
    subscriberNumber = vaNumber.drop(5),
    customerName = "BUDI SANTOSO",
    billAmount = 350_000,
    adminFee = 2_500,
    totalAmount = 352_500,
    currency = "IDR",
    canPayAgain = true,
)

private val previewTransactions = listOf(
    previewTransaction(1, "Pajak Daerah Belitung", "9053280000123456"),
    previewTransaction(2, "PBB Palembang", "9045800000123457"),
    previewTransaction(3, "BPHTB Palembang", "9004000000123458"),
    previewTransaction(4, "PBB Lubuklinggau", "9011900000123459"),
    previewTransaction(5, "PBB Ogan Ilir", "9010000000123460"),
)

@Preview(name = "Normal", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountRecentTransactionsPreview() {
    VirtualAccountRecentTransactionsScreen(
        state = VirtualAccountRecentTransactionsState(
            transactions = previewTransactions,
            isLoading = false
        ),
        onIntent = {},
    )
}

@Preview(name = "Loading", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountRecentTransactionsLoadingPreview() {
    VirtualAccountRecentTransactionsScreen(
        state = VirtualAccountRecentTransactionsState(isLoading = true),
        onIntent = {},
    )
}

@Preview(name = "Empty", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountRecentTransactionsEmptyPreview() {
    VirtualAccountRecentTransactionsScreen(
        state = VirtualAccountRecentTransactionsState(isLoading = false),
        onIntent = {},
    )
}

@Preview(name = "Error", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountRecentTransactionsErrorPreview() {
    VirtualAccountRecentTransactionsScreen(
        state = VirtualAccountRecentTransactionsState(isLoading = false, isError = true),
        onIntent = {},
    )
}

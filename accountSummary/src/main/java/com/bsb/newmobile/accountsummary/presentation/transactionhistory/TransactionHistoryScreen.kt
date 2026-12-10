package com.bsb.newmobile.accountsummary.presentation.transactionhistory

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.accountsummary.domain.model.TransactionCategoryFilter
import com.bsb.newmobile.accountsummary.domain.model.TransactionDirection
import com.bsb.newmobile.accountsummary.domain.model.TransactionHistoryItem
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.MoveBalanceAccountsBottomSheet
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.MoveBalanceAmountBottomSheet
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDateHeader
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDateHeaderShimmer
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDatePickerBottomSheet
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionEmptyStateView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionFailedLoadView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionFilterBottomSheet
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionItemRow
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionItemShimmer
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.UserAccountsBottomSheet
import com.bsb.newmobile.core.state.RenderAppend
import com.bsb.newmobile.core.utils.CommonUtils.copyTextToClipboard
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.BsbSavingInfoCard
import com.bsb.newmobile.coreui.BsbSavingInfoCardIcons
import com.bsb.newmobile.coreui.BsbSavingInfoCardVariant
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.spacer.Spacer
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.chip.BsbFilterChipsSection
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarPosition
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.screen.stateview.TransactionEmptyFilterView
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount
import kotlinx.coroutines.launch

private const val TRANSACTION_SHIMMER_ITEM_COUNT = 6
private const val TRANSACTION_APPEND_SHIMMER_ITEM_COUNT = 3

@Composable
fun TransactionHistoryRoute(
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = hiltViewModel(),
    onNavigateToTransfer: () -> Unit = {},
    onNavigateToTransferMpin: (String) -> Unit = {},
    onNavigateToOtherAccounts: () -> Unit = {},
    onNavigateToDetail: (TransactionHistoryItem) -> Unit = {},
    refreshSignal: Int = 0,
    reloadSignal: Int = 0,
    accountSource: TransactionHistoryAccountSource? = null,
    onRefreshAccount: () -> Unit = {},
    onPrimaryAccountChanged: (UserAccount) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.transactions.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val isHosted = accountSource != null

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.onIntent(TransactionHistoryIntent.InvalidateAccountList)
        }
        if (!isHosted) {
            viewModel.onIntent(TransactionHistoryIntent.LoadData)
        }
    }

    LaunchedEffect(reloadSignal) {
        viewModel.onIntent(TransactionHistoryIntent.Reload(reloadSignal))
    }

    LaunchedEffect(accountSource) {
        accountSource?.let { viewModel.onIntent(TransactionHistoryIntent.SyncPrimaryAccount(it)) }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TransactionHistoryEffect.ShowSnackBar -> {
                    this@LaunchedEffect.launch { snackbarHostState.showSnackbar(effect.message) }
                }

                TransactionHistoryEffect.NavigateToTransfer -> {
                    onNavigateToTransfer()
                }

                is TransactionHistoryEffect.NavigateToTransferMpin -> {
                    onNavigateToTransferMpin(effect.quoteId)
                }

                TransactionHistoryEffect.NavigateToOtherAccounts -> {
                    onNavigateToOtherAccounts()
                }

                is TransactionHistoryEffect.NavigateToDetail -> {
                    onNavigateToDetail(effect.item)
                }

                is TransactionHistoryEffect.PrimaryAccountChanged -> {
                    onPrimaryAccountChanged(effect.account)
                }
            }
        }
    }

    TransactionHistoryScreen(
        state = state,
        lazyPagingItems = lazyPagingItems,
        snackbarHostState = snackbarHostState,
        onRefreshAccount = {
            if (isHosted) {
                onRefreshAccount()
            } else {
                viewModel.onIntent(TransactionHistoryIntent.RefreshAccount)
            }
        },
        onIntent = { intent ->
            if (intent is TransactionHistoryIntent.CopyAccountNumber) {
                val targetNumber = intent.accountNumber.ifBlank { state.accountNumber }
                val account = state.accounts.firstOrNull { it.accountNumber == targetNumber }
                    ?: state.selectedAccount
                val textToCopy = if (account != null && account.ownerName.isNotBlank()) {
                    "${account.accountNumber}\n${account.ownerName}"
                } else {
                    targetNumber
                }
                context.copyTextToClipboard(textToCopy)
            }
            viewModel.onIntent(intent)
        },
        modifier = modifier,
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(TransactionHistoryIntent.DismissGeneralError) },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionHistoryScreen(
    state: TransactionHistoryState,
    lazyPagingItems: LazyPagingItems<TransactionHistoryUiItem>,
    snackbarHostState: SnackbarHostState,
    onIntent: (TransactionHistoryIntent) -> Unit,
    modifier: Modifier = Modifier,
    onRefreshAccount: () -> Unit = {},
) {
    var isDateRangeExceed30Days by remember { mutableStateOf(false) }
    var isApplyingFilter by remember { mutableStateOf(false) }

    val exceed30DaysSnackbarHostState = remember { SnackbarHostState() }
    val exceed30DaysMessage = stringResource(R.string.error_date_range_exceed_30_days)

    LaunchedEffect(isDateRangeExceed30Days) {
        if (isDateRangeExceed30Days) {
            exceed30DaysSnackbarHostState.showSnackbar(
                message = exceed30DaysMessage,
                duration = SnackbarDuration.Indefinite,
            )
        } else {
            exceed30DaysSnackbarHostState.currentSnackbarData?.dismiss()
        }
    }
    val refreshLoadState = lazyPagingItems.loadState.refresh
    val isRefreshing = refreshLoadState is LoadState.Loading &&
            lazyPagingItems.itemCount > 0 && !isApplyingFilter
    val showFilterLoading = isApplyingFilter &&
            refreshLoadState is LoadState.Loading && !state.isAccountsError

    LaunchedEffect(refreshLoadState, state.isAccountsError) {
        if (refreshLoadState is LoadState.NotLoading ||
            refreshLoadState is LoadState.Error || state.isAccountsError
        ) {
            isApplyingFilter = false
        }
    }

    val displayAccountNumber = state.accountNumber.ifEmpty { "-" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BsbPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                lazyPagingItems.refresh()
                onRefreshAccount()
            },
            modifier = Modifier.fillMaxSize(),
            indicatorModifier = Modifier.statusBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ponytail: card and section title kept fixed at top; upgrade to nested scroll connection if collapsible header needed
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = Bsb.Illustration.BackgroundTopHalf),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth,
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = Dimension.SIZE_16)
                            .padding(top = Dimension.SIZE_16),
                    ) {
                        BsbSavingInfoCard(
                            modifier = Modifier.shadow(
                                elevation = Dimension.SIZE_2,
                                shape = RoundedCornerShape(Dimension.SIZE_20)
                            ),
                            accountNumber = displayAccountNumber,
                            balance = state.balance,
                            accountType = state.accountType,
                            variant = BsbSavingInfoCardVariant.BALANCE,
                            balanceVisible = state.isBalanceVisible,
                            isBalanceError = state.isAccountsError,
                            isLoading = state.isAccountsLoading && state.accountNumber.isBlank(),
                            onRetryBalanceClick = if (state.isAccountsError) {
                                onRefreshAccount
                            } else null,
                            onCopyClick = {
                                onIntent(
                                    TransactionHistoryIntent.CopyAccountNumber(
                                        displayAccountNumber
                                    )
                                )
                            },
                            onBalanceVisibilityChange = { onIntent(TransactionHistoryIntent.ToggleBalanceVisibility) },
                            onOtherAccountsClick = { onIntent(TransactionHistoryIntent.ViewOtherAccounts) },
                            icons = BsbSavingInfoCardIcons(
                                copy = Bsb.Icon.sys.copySmall,
                                visible = Bsb.Icon.sys.visibilityOn,
                                hidden = Bsb.Icon.sys.visibilityOff,
                                arrowRight = Bsb.Icon.sys.arrowRight,
                            ),
                            bottomContent = {
                                // Button Move Balance
                                BsbButton(
                                    text = stringResource(R.string.action_transfer_funds),
                                    onClick = { onIntent(TransactionHistoryIntent.OpenMoveBalanceAccountSelection) },
                                    leadingIconRes = Bsb.Icon.sys.moveBalance,
                                    variant = BsbButtonVariant.PRIMARY,
                                    enabled = !state.isAccountsError && !state.isAccountsLoading && state.accountNumber.isNotBlank() && state.accountNumber != "-",
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = Dimension.SIZE_36,
                                    contentPadding = PaddingValues(
                                        horizontal = Dimension.SIZE_24,
                                        vertical = Dimension.SIZE_8
                                    )
                                )
                            },
                        )
                        Spacer(Dimension.SIZE_16)
                    }
                }

                // Section Title & Search Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = Dimension.SIZE_16),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.title_this_month_transactions),
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimension.SIZE_8))
                            .safeClickable(
                                role = Role.Button,
                                onClick = { onIntent(TransactionHistoryIntent.OpenFilterBottomSheet) },
                            )
                            .padding(
                                vertical = Dimension.SIZE_4,
                                horizontal = Dimension.SIZE_4
                            ),
                    ) {
                        Icon(
                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_search),
                            contentDescription = stringResource(R.string.action_search_transactions),
                            tint = Bsb.Color.Icons.Brand500,
                            modifier = Modifier.size(Dimension.SIZE_18),
                        )
                        Text(
                            text = stringResource(R.string.action_search_transactions),
                            style = Bsb.Font.BodyXS.Bold,
                            color = Bsb.Color.Text.Brand500,
                        )
                    }
                }

                Spacer(Dimension.SIZE_16)

                // Filter Chips Section (Reset & Selected Filter Chips)
                if (!state.activeFilter.isDefault) {
                    BsbFilterChipsSection(
                        dateRangeLabel = state.activeFilter.formattedChipRange(),
                        selectedFilterLabel = state.activeFilter.categoryFilter
                            .takeIf { it != TransactionCategoryFilter.ALL }
                            ?.label,
                        onResetClick = {
                            isApplyingFilter = true
                            onIntent(TransactionHistoryIntent.ResetFilter)
                        },
                        onDateChipClick = { onIntent(TransactionHistoryIntent.OpenDatePickerBottomSheet) },
                        onFilterChipClick = { onIntent(TransactionHistoryIntent.OpenFilterBottomSheet) },
                    )
                    Spacer(Dimension.SIZE_8)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    when {
                        state.isAccountsError || lazyPagingItems.loadState.refresh is LoadState.Error -> {
                            item(key = "initial_error") {
                                val description = if (state.isAccountsError) {
                                    stringResource(R.string.desc_failed_load_balance_transaction)
                                } else {
                                    stringResource(R.string.desc_failed_load_transaction)
                                }

                                TransactionFailedLoadView(
                                    descriptionText = description,
                                    onRetryClick = if (state.isAccountsError) null else {
                                        {
                                            isApplyingFilter = true
                                            lazyPagingItems.refresh()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimension.SIZE_24),
                                )
                            }
                        }

                        state.isAccountsLoading || showFilterLoading || (lazyPagingItems.loadState.refresh is LoadState.Loading && !isRefreshing) -> {
                            stickyHeader(key = "initial_loading_header") {
                                TransactionDateHeaderShimmer()
                            }
                            items(
                                count = TRANSACTION_SHIMMER_ITEM_COUNT,
                                key = { index -> "initial_loading_$index" },
                            ) {
                                TransactionItemShimmer()
                            }
                        }

                        lazyPagingItems.itemCount == 0 && lazyPagingItems.loadState.refresh is LoadState.NotLoading -> {
                            item(key = "initial_empty") {
                                if (!state.activeFilter.isDefault) {
                                    TransactionEmptyFilterView()
                                } else {
                                    TransactionEmptyStateView()
                                }
                            }
                        }

                        else -> {
                            var index = 0
                            while (index < lazyPagingItems.itemCount) {
                                when (val item = lazyPagingItems.peek(index)) {
                                    is TransactionHistoryUiItem.Header -> {
                                        val headerKey = item.key
                                        val dateText = item.dateText
                                        stickyHeader(
                                            key = headerKey,
                                            contentType = "header",
                                        ) {
                                            TransactionDateHeader(dateText = dateText)
                                        }
                                        index++
                                    }

                                    is TransactionHistoryUiItem.Row -> {
                                        val startIndex = index
                                        while (index < lazyPagingItems.itemCount && lazyPagingItems.peek(index) is TransactionHistoryUiItem.Row) {
                                            index++
                                        }
                                        val count = index - startIndex
                                        items(
                                            count = count,
                                            key = { offset -> lazyPagingItems.itemKey { it.key }(startIndex + offset) },
                                            contentType = { "row" },
                                        ) { offset ->
                                            val currentItem = lazyPagingItems[startIndex + offset]
                                            if (currentItem is TransactionHistoryUiItem.Row) {
                                                TransactionItemRow(
                                                    item = currentItem.item,
//                                                    onItemClick = {
//                                                        onIntent(
//                                                            TransactionHistoryIntent.ClickTransaction(
//                                                                it
//                                                            )
//                                                        )
//                                                    },
                                                )
                                            }
                                        }
                                    }

                                    null -> {
                                        index++
                                    }
                                }
                            }

                            RenderAppend(
                                items = lazyPagingItems,
                                onLoading = {
                                    Column {
                                        repeat(TRANSACTION_APPEND_SHIMMER_ITEM_COUNT) {
                                            TransactionItemShimmer()
                                        }
                                    }
                                },
                                onError = { _, message ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Dimension.SIZE_16),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.error_failed_to_load_more,
                                                message
                                            ),
                                            style = Bsb.Font.BodyXS.Regular,
                                            color = Bsb.Color.Primitive.Neutral700,
                                        )
                                        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
                                        BsbButton(
                                            text = stringResource(R.string.action_retry),
                                            onClick = { lazyPagingItems.retry() },
                                            variant = BsbButtonVariant.SECONDARY,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        BsbSnackbarHost(
            hostState = snackbarHostState,
            variant = BsbSnackbarVariant.SUCCESS,
        )

        if (state.isFilterBottomSheetVisible) {
            TransactionFilterBottomSheet(
                currentFilter = state.activeFilter,
                onApplyFilter = { newFilter ->
                    isApplyingFilter = true
                    onIntent(TransactionHistoryIntent.ApplyFilter(newFilter))
                },
                onOpenDatePicker = {
                    onIntent(TransactionHistoryIntent.DismissFilterBottomSheet)
                    onIntent(TransactionHistoryIntent.OpenDatePickerBottomSheet)
                },
                onDismissRequest = {
                    onIntent(TransactionHistoryIntent.DismissFilterBottomSheet)
                },
            )
        }

        if (state.isDatePickerBottomSheetVisible) {
            TransactionDatePickerBottomSheet(
                initialStartDate = state.activeFilter.startDate,
                initialEndDate = state.activeFilter.endDate,
                onDateRangeSelected = { start, end ->
                    isDateRangeExceed30Days = false
                    isApplyingFilter = true
                    onIntent(TransactionHistoryIntent.SelectDateRange(start, end))
                    onIntent(TransactionHistoryIntent.OpenFilterBottomSheet)
                },
                onExceed30DaysChanged = { exceed ->
                    isDateRangeExceed30Days = exceed
                },
                onDismissRequest = {
                    isDateRangeExceed30Days = false
                    onIntent(TransactionHistoryIntent.DismissDatePickerBottomSheet)
                },
            )
        }

        BsbSnackbarHost(
            hostState = exceed30DaysSnackbarHostState,
            containerColor = Bsb.Color.Primitive.Secondary500,
            contentColor = Color.White,
            showIcon = false,
            durationMs = null,
            position = BsbSnackbarPosition.TOP,
            trailingContent = {
                Icon(
                    painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_close),
                    contentDescription = stringResource(com.bsb.newmobile.coreui.R.string.action_close),
                    tint = Color.White,
                    modifier = Modifier
                        .size(Dimension.SIZE_20)
                        .safeClickable {
                            isDateRangeExceed30Days = false
                        },
                )
            },
        )

        if (state.isAccountsBottomSheetVisible) {
            UserAccountsBottomSheet(
                accounts = state.displayedAccounts,
                selectedAccountNumber = state.accountNumber,
                isLoading = state.isAccountListLoading,
                title = stringResource(R.string.choose_source_account),
                onSelectAccount = { accountNumber ->
                    isApplyingFilter = true
                    onIntent(TransactionHistoryIntent.SelectPrimaryAccount(accountNumber))
                },
                onCopyAccountNumber = { accountNumber ->
                    onIntent(TransactionHistoryIntent.CopyAccountNumber(accountNumber))
                },
                onDismissRequest = {
                    onIntent(TransactionHistoryIntent.DismissAccountsBottomSheet)
                },
            )
        }

        if (state.isMoveBalanceAccountSheetVisible) {
            MoveBalanceAccountsBottomSheet(
                accounts = state.accounts,
                selectedAccountNumber = state.accountNumber,
                isLoading = state.isAccountListLoading,
                onSelectAccount = { accountNumber ->
                    onIntent(TransactionHistoryIntent.SelectMoveBalanceAccount(accountNumber))
                },
                onCopyAccountNumber = { accountNumber ->
                    onIntent(TransactionHistoryIntent.CopyAccountNumber(accountNumber))
                },
                onDismissRequest = {
                    onIntent(TransactionHistoryIntent.DismissMoveBalanceAccountSelection)
                },
            )
        }

        if (state.isMoveBalanceAmountSheetVisible) {
            MoveBalanceAmountBottomSheet(
                sourceAccount = state.selectedAccount,
                destinationAccount = state.moveBalanceSelectedAccount,
                isLoading = state.isMoveBalanceLoading,
                onConfirmTransfer = { amount ->
                    onIntent(TransactionHistoryIntent.SubmitMoveBalanceTransfer(amount))
                },
                onDismissRequest = {
                    onIntent(TransactionHistoryIntent.DismissMoveBalanceAmountSheet)
                },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun TransactionHistoryScreenPreview() {
    com.bsb.newmobile.coreui.theme.BsbTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
        ) {
            TransactionDateHeader(dateText = "29 Agustus 2025")
            TransactionItemRow(
                item = TransactionHistoryItem(
                    id = "1",
                    transactedAt = "2025-08-29",
                    dateGroupKey = "2025-08-29",
                    formattedDateHeader = "29 Agustus 2025",
                    category = "TRANSFER",
                    categoryLabel = "Transfer",
                    title = "QR KE DAHLAN STORE",
                    description = "940165 EBKMOBIL MOB TRX DB",
                    accountNumber = "1988877771",
                    direction = TransactionDirection.DEBIT,
                    amount = 500000L,
                    formattedAmount = "- Rp500,000",
                    reference = "REF123",
                ),
                onItemClick = {},
            )
        }
    }
}

package com.bsb.newmobile.dashboard.presentation.message

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDateHeaderShimmer
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDatePickerBottomSheet
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionEmptyStateView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionFailedLoadView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionItemShimmer
import com.bsb.newmobile.core.state.RenderAppend
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.molecule.chip.BsbFilterChipsSection
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarPosition
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.presentation.message.components.MessageCategorySection
import com.bsb.newmobile.dashboard.presentation.message.components.MessageDateHeader
import com.bsb.newmobile.dashboard.presentation.message.components.MessageEmptyFilterView
import com.bsb.newmobile.dashboard.presentation.message.components.MessageEmptyView
import com.bsb.newmobile.dashboard.presentation.message.components.MessageFilterBottomSheet
import com.bsb.newmobile.dashboard.presentation.message.components.MessageHeaderSection
import com.bsb.newmobile.dashboard.presentation.message.components.MessageItemRow
import com.bsb.newmobile.accountsummary.R as AccountSummaryR

private const val MESSAGE_SHIMMER_ITEM_COUNT = 6

@Composable
fun MessageRoute(
    modifier: Modifier = Modifier,
    viewModel: MessageViewModel = hiltViewModel(),
    onNavigateToDetail: (MessageItem) -> Unit = {},
    onNavigateToTransferAck: (String) -> Unit = {},
    reloadSignal: Int = 0,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.messages.collectAsLazyPagingItems()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onIntent(MessageIntent.ResetFilter)
        }
    }

    LaunchedEffect(reloadSignal) {
        viewModel.onIntent(MessageIntent.Reload(reloadSignal))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MessageEffect.NavigateToDetail -> {
                    onNavigateToDetail(effect.item)
                    val reference =
                        effect.item.reference?.takeIf { it.isNotBlank() } ?: effect.item.id
                    onNavigateToTransferAck(reference)
                }
            }
        }
    }

    MessageScreen(
        state = state,
        lazyPagingItems = lazyPagingItems,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun MessageScreen(
    state: MessageState,
    lazyPagingItems: LazyPagingItems<MessageUiItem>,
    onIntent: (MessageIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageScreenContent(
        state = state,
        lazyPagingItems = lazyPagingItems,
        onIntent = onIntent,
        modifier = modifier,
    )
}

@Composable
fun MessageScreen(
    state: MessageState,
    onIntent: (MessageIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageScreenContent(
        state = state,
        lazyPagingItems = null,
        onIntent = onIntent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageScreenContent(
    state: MessageState,
    lazyPagingItems: LazyPagingItems<MessageUiItem>?,
    onIntent: (MessageIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDateRangeExceed30Days by remember { mutableStateOf(false) }

    val exceed30DaysSnackbarHostState = remember { SnackbarHostState() }
    val exceed30DaysMessage = stringResource(AccountSummaryR.string.error_date_range_exceed_30_days)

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

    val refreshLoadState = lazyPagingItems?.loadState?.refresh
    val isRefreshing = refreshLoadState is LoadState.Loading && lazyPagingItems.itemCount > 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Bsb.Color.BG.LightFff)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BsbTopBar(
                title = stringResource(R.string.menu_nav_messages),
                variant = BsbTopBarVariant.BRANDED,
            )

            MessageCategorySection(
                selectedCategory = state.selectedCategory,
                onCategorySelected = { category -> onIntent(MessageIntent.SelectCategory(category)) },
            )
            if (state.selectedCategory == MessageCategory.PAYMENT_PURCHASE) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item(key = "coming_soon") {
                        MessageEmptyView(
                            modifier = Modifier.fillParentMaxSize()
                        )
                    }
                }
            } else {
                BsbPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { lazyPagingItems?.refresh() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (state.selectedCategory == MessageCategory.PAYMENT_PURCHASE) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item(key = "coming_soon") {
                                MessageEmptyView(
                                    modifier = Modifier.fillParentMaxSize()
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        MessageHeaderSection(
                            onSearchClick = { onIntent(MessageIntent.OpenFilterBottomSheet) }
                        )

                        if (!state.activeFilter.isDefault) {
                            BsbFilterChipsSection(
                                dateRangeLabel = state.activeFilter.formattedChipRange(),
                                selectedFilterLabel = state.activeFilter.statusFilter
                                    .takeIf { it != MessageStatusFilter.ALL }
                                    ?.let { stringResource(it.labelRes) },
                                contentPadding = PaddingValues(
                                    start = Dimension.SIZE_24,
                                    end = Dimension.SIZE_24,
                                    bottom = Dimension.SIZE_16,
                                ),
                                onResetClick = { onIntent(MessageIntent.ResetFilter) },
                                onDateChipClick = { onIntent(MessageIntent.OpenDatePickerBottomSheet) },
                                onFilterChipClick = { onIntent(MessageIntent.OpenFilterBottomSheet) },
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            if (lazyPagingItems != null) {
                                when {
                                    lazyPagingItems.itemCount == 0 && refreshLoadState is LoadState.Error -> {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            item(key = "initial_error") {
                                                TransactionFailedLoadView(
                                                    onRetryClick = { lazyPagingItems.refresh() },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = Dimension.SIZE_24),
                                                )
                                            }
                                        }
                                    }

                                    lazyPagingItems.itemCount == 0 && refreshLoadState is LoadState.Loading -> {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            item(key = "initial_loading_header") {
                                                TransactionDateHeaderShimmer()
                                            }
                                            items(
                                                count = MESSAGE_SHIMMER_ITEM_COUNT,
                                                key = { index -> "initial_loading_$index" },
                                            ) {
                                                TransactionItemShimmer()
                                            }
                                        }
                                    }

                                    lazyPagingItems.itemCount == 0 && refreshLoadState is LoadState.NotLoading -> {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            item(key = "initial_empty") {
                                                if (!state.activeFilter.isDefault) {
                                                    MessageEmptyFilterView(
                                                        modifier = Modifier.fillParentMaxSize()
                                                    )
                                                } else {
                                                    TransactionEmptyStateView(
                                                        title = stringResource(R.string.title_empty_transfer_message),
                                                        description = stringResource(R.string.desc_empty_transfer_message),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    else -> {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(
                                                count = lazyPagingItems.itemCount,
                                                key = lazyPagingItems.itemKey { it.key },
                                                contentType = lazyPagingItems.itemContentType { it::class },
                                            ) { index ->
                                                when (val item = lazyPagingItems[index]) {
                                                    is MessageUiItem.Header -> {
                                                        MessageDateHeader(dateLabel = item.dateLabel)
                                                    }

                                                    is MessageUiItem.Row -> {
                                                        MessageItemRow(
                                                            item = item.item,
                                                            onClick = {
                                                                onIntent(
                                                                    MessageIntent.ClickMessage(
                                                                        item.item
                                                                    )
                                                                )
                                                            },
                                                            modifier = Modifier.padding(horizontal = Dimension.SIZE_24)
                                                        )
                                                    }

                                                    null -> Unit
                                                }
                                            }

                                            RenderAppend(
                                                items = lazyPagingItems,
                                                onLoading = {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(Dimension.SIZE_16),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(Dimension.SIZE_24),
                                                            strokeWidth = Dimension.SIZE_2,
                                                            color = Bsb.Color.Primitive.LegacyPrimary1,
                                                        )
                                                    }
                                                },
                                                onError = { _, _ ->
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .safeClickable { lazyPagingItems.retry() }
                                                            .padding(Dimension.SIZE_16),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = stringResource(R.string.empty_state_action),
                                                            style = Bsb.Font.BodyXS.Bold,
                                                            color = Bsb.Color.Primitive.LegacyPrimary1,
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Fallback for Preview / local mock tests
                                if (state.isFilterResultEmpty) {
                                    MessageEmptyFilterView(
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (state.isEmpty) {
                                    TransactionEmptyStateView(
                                        title = stringResource(R.string.title_empty_transfer_message),
                                        description = stringResource(R.string.desc_empty_transfer_message),
                                    )
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        state.messageGroups.forEach { group ->
                                            stickyHeader(key = "header_${group.date}") {
                                                MessageDateHeader(dateLabel = group.dateLabel)
                                            }
                                            items(
                                                items = group.items,
                                                key = { "item_${it.id}" }) { message ->
                                                MessageItemRow(
                                                    item = message,
                                                    onClick = {
                                                        onIntent(
                                                            MessageIntent.ClickMessage(
                                                                message
                                                            )
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .padding(horizontal = Dimension.SIZE_24)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isFilterBottomSheetVisible) {
            MessageFilterBottomSheet(
                tempFilter = state.draftFilter,
                onFilterChange = { filter -> onIntent(MessageIntent.UpdateDraftFilter(filter)) },
                onApplyFilter = { onIntent(MessageIntent.ApplyFilter) },
                onOpenDatePicker = { onIntent(MessageIntent.OpenDatePickerBottomSheet) },
                onDismissRequest = {
                    onIntent(MessageIntent.DismissFilterBottomSheet)
                },
            )
        }

        if (state.isDatePickerBottomSheetVisible) {
            TransactionDatePickerBottomSheet(
                initialStartDate = state.draftFilter.startDate,
                initialEndDate = state.draftFilter.endDate,
                onDateRangeSelected = { start, end ->
                    isDateRangeExceed30Days = false
                    onIntent(MessageIntent.SelectDateRange(start, end))
                },
                onExceed30DaysChanged = { exceed ->
                    isDateRangeExceed30Days = exceed
                },
                onDismissRequest = {
                    isDateRangeExceed30Days = false
                    onIntent(MessageIntent.DismissDatePickerBottomSheet)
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
                        .safeClickable { isDateRangeExceed30Days = false },
                )
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun MessageScreenPreview() {
    MessageScreen(
        state = MessageState(
            allMessageGroups = MessageSampleData.transferMessages,
            messageGroups = MessageSampleData.transferMessages,
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun MessageScreenFilterEmptyPreview() {
    MessageScreen(
        state = MessageState(
            allMessageGroups = MessageSampleData.transferMessages,
            activeFilter = MessageFilterState(
                startDate = "2025-08-01",
                endDate = "2025-08-06",
                statusFilter = MessageStatusFilter.SUCCESS,
            ),
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun MessageScreenEmptyPreview() {
    MessageScreen(
        state = MessageState(selectedCategory = MessageCategory.PAYMENT_PURCHASE),
        onIntent = {}
    )
}

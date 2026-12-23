package com.bsb.newmobile.dashboard.presentation.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionDateHeaderShimmer
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionEmptyStateView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionFailedLoadView
import com.bsb.newmobile.accountsummary.presentation.transactionhistory.components.TransactionItemShimmer
import com.bsb.newmobile.core.state.RenderAppend
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.molecule.chip.BsbCategoryChipRow
import com.bsb.newmobile.coreui.molecule.pulltorefresh.BsbPullToRefreshBox
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarPosition
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationUnreadSummary
import com.bsb.newmobile.dashboard.presentation.common.stickyDateItems
import com.bsb.newmobile.dashboard.presentation.message.components.MessageDateHeader
import com.bsb.newmobile.dashboard.presentation.notification.components.MarkAllAsReadAction
import com.bsb.newmobile.dashboard.presentation.notification.components.NotificationItemRow
import kotlinx.coroutines.flow.flowOf

private const val SHIMMER_ITEM_COUNT = 6

@Composable
fun NotificationRoute(
    onBack: () -> Unit,
    onNavigateToTransferAck: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val items = viewModel.notifications.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val markAllFailedMessage = stringResource(R.string.error_mark_all_as_read)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                NotificationEffect.NavigateBack -> onBack()
                is NotificationEffect.NavigateToTransferAck -> onNavigateToTransferAck(effect.reference)
                NotificationEffect.ShowMarkAllFailed -> snackbarHostState.showSnackbar(markAllFailedMessage)
            }
        }
    }

    NotificationScreen(
        state = state,
        items = items,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun NotificationScreen(
    state: NotificationState,
    items: LazyPagingItems<NotificationUiItem>,
    onIntent: (NotificationIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val refreshLoadState = items.loadState.refresh
    // The count and the list come from different sources, so either one can reveal unread items
    val hasUnread = state.unreadSummary.countFor(state.selectedTab.category) > 0 ||
        items.itemSnapshotList.items.any { it is NotificationUiItem.Row && !it.item.isRead }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Bsb.Color.BG.LightFff)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            BsbTopBar(
                title = stringResource(R.string.title_notification),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(NotificationIntent.Back) },
            )

            BsbCategoryChipRow(
                items = NotificationTab.entries,
                selected = state.selectedTab,
                label = { stringResource(it.labelRes) },
                badgeCount = { state.unreadSummary.countFor(it.category) },
                onSelect = { onIntent(NotificationIntent.SelectTab(it)) },
            )

            BsbPullToRefreshBox(
                isRefreshing = refreshLoadState is LoadState.Loading && items.itemCount > 0,
                onRefresh = { items.refresh() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    when {
                        items.itemCount == 0 && refreshLoadState is LoadState.Error -> item {
                            TransactionFailedLoadView(
                                onRetryClick = { items.refresh() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimension.SIZE_24),
                            )
                        }

                        items.itemCount == 0 && refreshLoadState is LoadState.Loading -> {
                            item { TransactionDateHeaderShimmer() }
                            items(SHIMMER_ITEM_COUNT) { TransactionItemShimmer() }
                        }

                        items.itemCount == 0 -> item {
                            TransactionEmptyStateView(
                                title = stringResource(R.string.title_empty_notification),
                                description = stringResource(R.string.desc_empty_notification),
                            )
                        }

                        else -> {
                            stickyDateItems(
                                items = items,
                                isHeader = { it is NotificationUiItem.Header },
                                key = { it.key },
                            ) { uiItem ->
                                when (uiItem) {
                                    is NotificationUiItem.Header -> MessageDateHeader(
                                        dateLabel = uiItem.dateLabel,
                                        trailing = if (uiItem.isFirst && hasUnread) {
                                            {
                                                MarkAllAsReadAction(
                                                    onClick = { onIntent(NotificationIntent.MarkAllAsRead) }
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                    )

                                    is NotificationUiItem.Row -> NotificationItemRow(
                                        item = uiItem.item,
                                        onClick = { onIntent(NotificationIntent.ClickNotification(uiItem.item)) },
                                    )
                                }
                            }

                            RenderAppend(
                                items = items,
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
                                            .safeClickable { items.retry() }
                                            .padding(Dimension.SIZE_16),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.empty_state_action),
                                            style = Bsb.Font.BodyXS.Bold,
                                            color = Bsb.Color.Primitive.LegacyPrimary1,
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
            position = BsbSnackbarPosition.TOP,
        )
    }
}

private fun previewRow(
    id: String,
    title: String,
    body: String,
    isRead: Boolean,
    category: NotificationCategory = NotificationCategory.TRANSACTION,
) = NotificationUiItem.Row(
    NotificationRowUi(
        id = id,
        category = category,
        title = title,
        body = body,
        isRead = isRead,
        iconRes = notificationIcon(category, title),
        reference = null,
        dateGroupKey = "2026-08-29",
        dateLabel = "29 Agustus 2026",
    )
)

@Composable
private fun NotificationScreenPreviewContent(
    state: NotificationState,
    uiItems: List<NotificationUiItem>,
) {
    val loaded = LoadState.NotLoading(endOfPaginationReached = true)
    val items = remember(uiItems) {
        flowOf(PagingData.from(uiItems, sourceLoadStates = LoadStates(loaded, loaded, loaded)))
    }.collectAsLazyPagingItems()

    NotificationScreen(state = state, items = items, onIntent = {})
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NotificationScreenPreview() {
    NotificationScreenPreviewContent(
        state = NotificationState(
            unreadSummary = NotificationUnreadSummary(transaction = 12, promo = 10, info = 11),
        ),
        uiItems = listOf(
            NotificationUiItem.Header("29 Agustus 2026", isFirst = true),
            previewRow("1", "Pembayaran VA Berhasil", "Pembayaran sebesar Rp252.500 dari rekening utama berhasil.", false),
            previewRow("2", "Top Up GoPay Berhasil", "Transaksi Top up sebesar Rp100.000 telah berhasil.", true),
            previewRow("3", "Transfer Antar Bank Berhasil", "Pengiriman Rp1.000.000 ke rekening bank lain berhasil.", false),
            NotificationUiItem.Header("28 Agustus 2026", isFirst = false),
            previewRow("4", "Transfer Antar Bank BSB", "Transaksi transfer sesama sebesar Rp1.000.000 berhasil.", true),
        ),
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun NotificationScreenEmptyPreview() {
    NotificationScreenPreviewContent(
        state = NotificationState(selectedTab = NotificationTab.PROMO),
        uiItems = emptyList(),
    )
}

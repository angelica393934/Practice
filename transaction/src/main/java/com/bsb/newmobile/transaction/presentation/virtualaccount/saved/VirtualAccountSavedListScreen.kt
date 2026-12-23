package com.bsb.newmobile.transaction.presentation.virtualaccount.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bsb.newmobile.core.state.RenderAppend
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCardListShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCardShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountStateView
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.components.VirtualAccountSearchField
import com.bsb.newmobile.transaction.presentation.virtualaccount.recent.components.VirtualAccountNewPaymentBar
import com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components.VirtualAccountDeleteSavedBottomSheet
import com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components.VirtualAccountEditSavedBottomSheet
import com.bsb.newmobile.transaction.presentation.virtualaccount.saved.components.VirtualAccountSavedItemCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.bsb.newmobile.coreui.R as CoreUiR

private const val SHIMMER_ITEM_COUNT = 5
private const val APPEND_SHIMMER_ITEM_COUNT = 2

@Composable
fun VirtualAccountSavedListRoute(
    onNavigateBack: () -> Unit,
    onNavigateToNewPayment: () -> Unit,
    onNavigateToPay: (VirtualAccountSavedItem) -> Unit,
    viewModel: VirtualAccountSavedListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val savedItems = viewModel.savedItems.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val aliasUpdatedMessage = stringResource(R.string.msg_va_saved_alias_updated)
    val savedDeletedMessage = stringResource(R.string.msg_va_saved_deleted)
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToNewPayment by rememberUpdatedState(onNavigateToNewPayment)
    val currentOnNavigateToPay by rememberUpdatedState(onNavigateToPay)
    val currentAliasUpdatedMessage by rememberUpdatedState(aliasUpdatedMessage)
    val currentSavedDeletedMessage by rememberUpdatedState(savedDeletedMessage)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountSavedListEffect.NavigateBack -> currentOnNavigateBack()
                VirtualAccountSavedListEffect.NavigateToNewPayment -> currentOnNavigateToNewPayment()
                is VirtualAccountSavedListEffect.NavigateToPay -> currentOnNavigateToPay(effect.item)
                VirtualAccountSavedListEffect.RefreshSavedList -> savedItems.refresh()
                VirtualAccountSavedListEffect.ShowAliasUpdatedSnackbar -> {
                    launch { snackbarHostState.showSnackbar(currentAliasUpdatedMessage) }
                }

                VirtualAccountSavedListEffect.ShowSavedDeletedSnackbar -> {
                    launch { snackbarHostState.showSnackbar(currentSavedDeletedMessage) }
                }
            }
        }
    }

    VirtualAccountSavedListScreen(
        state = state,
        savedItems = savedItems,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun VirtualAccountSavedListScreen(
    state: VirtualAccountSavedListState,
    savedItems: LazyPagingItems<VirtualAccountSavedItem>,
    onIntent: (VirtualAccountSavedListIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    CommonUtils.TransparentStatusBarEffect()
    val focusManager = LocalFocusManager.current
    val refresh = savedItems.loadState.refresh

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                BsbTopBar(
                    title = stringResource(R.string.title_va_saved_list),
                    variant = BsbTopBarVariant.BRANDED,
                    onBackClick = { onIntent(VirtualAccountSavedListIntent.ClickBack) },
                )
            },
            bottomBar = {
                VirtualAccountNewPaymentBar(
                    onClick = { onIntent(VirtualAccountSavedListIntent.ClickNewPayment) },
                )
            },
            containerColor = Color.White,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Dimension.SIZE_16)
                    .padding(top = Dimension.SIZE_20),
            ) {
                VirtualAccountSearchField(
                    query = state.query,
                    hint = stringResource(R.string.hint_va_saved_search),
                    onQueryChange = { query ->
                        if (query.isEmpty()) {
                            onIntent(VirtualAccountSavedListIntent.ClearQuery)
                        } else {
                            onIntent(VirtualAccountSavedListIntent.QueryChanged(query))
                        }
                    },
                    onSearch = {
                        focusManager.clearFocus()
                        onIntent(VirtualAccountSavedListIntent.SubmitSearch)
                    },
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    when {
                        refresh is LoadState.Loading -> VirtualAccountItemCardListShimmer(
                            itemCount = SHIMMER_ITEM_COUNT,
                        )

                        refresh is LoadState.Error -> VirtualAccountStateView(
                            title = stringResource(R.string.title_va_saved_list_failed),
                            subtitle = stringResource(R.string.desc_va_saved_list_failed),
                            icon = Bsb.Illustration.EmptyFolder,
                            buttonText = stringResource(CoreUiR.string.try_again_button),
                            onButtonClick = savedItems::retry,
                        )

                        savedItems.itemCount == 0 && state.keyword.isBlank() -> VirtualAccountStateView(
                            title = stringResource(R.string.title_va_saved_list_empty),
                            subtitle = stringResource(R.string.desc_va_saved_list_empty),
                            icon = Bsb.Illustration.EmptyFolder,
                        )

                        savedItems.itemCount == 0 -> VirtualAccountStateView(
                            title = stringResource(R.string.title_va_saved_search_empty),
                            subtitle = stringResource(R.string.desc_va_saved_search_empty),
                            icon = Bsb.Illustration.EmptySearch,
                        )

                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = Dimension.SIZE_24),
                            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                        ) {
                            items(
                                count = savedItems.itemCount,
                                key = savedItems.itemKey { it.savedRecipientId },
                            ) { index ->
                                when (val item = savedItems[index]) {
                                    null -> VirtualAccountItemCardShimmer()
                                    else -> VirtualAccountSavedItemCard(
                                        item = item,
                                        onClick = { onIntent(VirtualAccountSavedListIntent.ClickItem(item)) },
                                        onEditClick = { onIntent(VirtualAccountSavedListIntent.ClickEdit(item)) },
                                        onDeleteClick = { onIntent(VirtualAccountSavedListIntent.ClickDelete(item)) },
                                    )
                                }
                            }

                            RenderAppend(
                                items = savedItems,
                                onLoading = {
                                    VirtualAccountItemCardListShimmer(itemCount = APPEND_SHIMMER_ITEM_COUNT)
                                },
                                onError = { _, _ ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BsbButton(
                                            text = stringResource(CoreUiR.string.try_again_button),
                                            onClick = savedItems::retry,
                                            variant = BsbButtonVariant.TEXT,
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
    }

    state.editingItem?.let { item ->
        VirtualAccountEditSavedBottomSheet(
            item = item,
            aliasInput = state.editAliasInput,
            isSaveEnabled = state.isEditSaveEnabled,
            isLoading = state.isSavingEdit,
            aliasErrorMessage = state.editAliasError,
            onAliasChanged = { onIntent(VirtualAccountSavedListIntent.UpdateEditAlias(it)) },
            onSave = { onIntent(VirtualAccountSavedListIntent.SaveEditAlias) },
            onDismiss = { onIntent(VirtualAccountSavedListIntent.DismissEditSheet) },
        )
    }

    state.deletingItem?.let { item ->
        VirtualAccountDeleteSavedBottomSheet(
            item = item,
            isLoading = state.isDeletingSaved,
            onConfirmDelete = { onIntent(VirtualAccountSavedListIntent.ConfirmDeleteSaved) },
            onDismiss = { onIntent(VirtualAccountSavedListIntent.DismissDeleteSheet) },
        )
    }

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = onIntent,
            onDismissRequest = { onIntent(VirtualAccountSavedListIntent.DismissGeneralError) },
        )
    }
}

private fun previewSavedItem(
    savedRecipientId: String,
    alias: String,
    customerName: String,
    vaNumber: String,
) = VirtualAccountSavedItem(
    savedRecipientId = savedRecipientId,
    alias = alias,
    serviceCode = "VA_PAJAK_BELITUNG",
    serviceName = "Pajak Daerah Belitung",
    categoryId = "CAT_PAJAK_DAERAH",
    categoryName = "Pajak Daerah",
    vaNumber = vaNumber,
    prefixCode = vaNumber.take(5),
    subscriberNumber = vaNumber.drop(5),
    customerName = customerName,
    billerReference = "BILL-BLT-202612-8821",
    format = VirtualAccountFormat(
        prefixCode = vaNumber.take(5),
        fullNumberLengths = listOf(15),
        subscriberNumberMinLength = 10,
        subscriberNumberMaxLength = 10,
        stripPrefixOnceOnly = true,
        inputHint = "Masukkan 10 digit nomor pelanggan",
    ),
)

private val previewSavedItems = listOf(
    previewSavedItem(
        savedRecipientId = "SAV-883920",
        alias = "Pajak Rumah Belitung",
        customerName = "BUDI SANTOSO",
        vaNumber = "905328000123456",
    ),
    previewSavedItem(
        savedRecipientId = "SAV-883921",
        alias = "Bayar Pajak Daerah 1",
        customerName = "ABDULLAH",
        vaNumber = "904588000123457",
    ),
)

@Composable
private fun previewPagingItems(
    items: List<VirtualAccountSavedItem> = emptyList(),
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = true),
    append: LoadState = LoadState.NotLoading(endOfPaginationReached = true),
): LazyPagingItems<VirtualAccountSavedItem> = remember(items, refresh, append) {
    MutableStateFlow(
        PagingData.from(
            data = items,
            sourceLoadStates = LoadStates(
                refresh = refresh,
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = append,
            ),
        )
    )
}.collectAsLazyPagingItems()

@Preview(name = "Normal", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountSavedListPreview() {
    VirtualAccountSavedListScreen(
        state = VirtualAccountSavedListState(),
        savedItems = previewPagingItems(items = previewSavedItems),
        onIntent = {},
    )
}

@Preview(name = "Loading", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountSavedListLoadingPreview() {
    VirtualAccountSavedListScreen(
        state = VirtualAccountSavedListState(),
        savedItems = previewPagingItems(refresh = LoadState.Loading),
        onIntent = {},
    )
}

@Preview(name = "Empty", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountSavedListEmptyPreview() {
    VirtualAccountSavedListScreen(
        state = VirtualAccountSavedListState(),
        savedItems = previewPagingItems(),
        onIntent = {},
    )
}

@Preview(name = "Search Not Found", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountSavedListSearchEmptyPreview() {
    VirtualAccountSavedListScreen(
        state = VirtualAccountSavedListState(
            query = "BPJS",
            keyword = "BPJS",
        ),
        savedItems = previewPagingItems(),
        onIntent = {},
    )
}

@Preview(name = "Error", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountSavedListErrorPreview() {
    VirtualAccountSavedListScreen(
        state = VirtualAccountSavedListState(),
        savedItems = previewPagingItems(refresh = LoadState.Error(IllegalStateException("Preview"))),
        onIntent = {},
    )
}

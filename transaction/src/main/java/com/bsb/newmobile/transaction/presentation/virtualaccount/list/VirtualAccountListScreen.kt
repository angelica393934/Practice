package com.bsb.newmobile.transaction.presentation.virtualaccount.list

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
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
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.state.RenderAppend
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCardListShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCardShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountStateView
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.components.VirtualAccountGroupHeader
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.components.VirtualAccountSearchField
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.components.VirtualAccountSearchFieldShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.list.components.VirtualAccountServiceItem
import com.bsb.newmobile.transaction.util.constants.VirtualAccountErrorCode
import kotlinx.coroutines.flow.MutableStateFlow
import com.bsb.newmobile.coreui.R as CoreUiR

private const val APPEND_SHIMMER_ITEM_COUNT = 2

@Composable
fun VirtualAccountListRoute(
    categoryId: String?,
    categoryName: String?,
    onNavigateBack: () -> Unit,
    onNavigateToService: (service: VirtualAccountService, subscriberNumber: String) -> Unit,
    viewModel: VirtualAccountListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val virtualAccounts = viewModel.virtualAccounts.collectAsLazyPagingItems()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToService by rememberUpdatedState(onNavigateToService)

    LaunchedEffect(categoryId, categoryName) {
        viewModel.onIntent(VirtualAccountListIntent.Initialize(categoryId, categoryName))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountListEffect.NavigateBack -> currentOnNavigateBack()
                is VirtualAccountListEffect.NavigateToService ->
                    currentOnNavigateToService(effect.service, effect.subscriberNumber)
            }
        }
    }

    VirtualAccountListScreen(
        state = state,
        virtualAccounts = virtualAccounts,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun VirtualAccountListScreen(
    state: VirtualAccountListState,
    virtualAccounts: LazyPagingItems<VirtualAccountListUiItem>,
    onIntent: (VirtualAccountListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val refresh = virtualAccounts.loadState.refresh
    val isRefreshing = state.searchParams != null && refresh is LoadState.Loading
    // Only the first load of a category, before anything is typed, shimmers the search field too
    val isSearchFieldShimmering = isRefreshing && state.isCategoryMode && state.query.isEmpty() &&
            virtualAccounts.itemCount == 0

    // Search opened from the category screen goes straight to typing
    LaunchedEffect(state.isInitialized) {
        if (state.isInitialized && !state.isCategoryMode) focusRequester.requestFocus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = state.categoryName ?: stringResource(R.string.title_virtual_account),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(VirtualAccountListIntent.ClickBack) },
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
            if (isSearchFieldShimmering) {
                VirtualAccountSearchFieldShimmer()
            } else {
                VirtualAccountSearchField(
                    query = state.query,
                    hint = stringResource(
                        if (state.isCategoryMode) R.string.hint_va_list_search else R.string.hint_va_search
                    ),
                    onQueryChange = { query ->
                        if (query.isEmpty()) {
                            onIntent(VirtualAccountListIntent.ClearQuery)
                        } else {
                            onIntent(VirtualAccountListIntent.QueryChanged(query))
                        }
                    },
                    onSearch = {
                        focusManager.clearFocus()
                        onIntent(VirtualAccountListIntent.SubmitSearch)
                    },
                    focusRequester = focusRequester,
                )
            }

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when {
                    !state.isInitialized -> Unit
                    state.isSearchPromptVisible -> VirtualAccountStateView(
                        title = stringResource(R.string.title_va_search_prompt),
                        subtitle = stringResource(R.string.desc_va_search_prompt),
                    )

                    isRefreshing -> VirtualAccountItemCardListShimmer()
                    refresh is LoadState.Error -> when (refresh.error.toVirtualAccountListError()) {
                        VirtualAccountListError.INVALID_VA_NUMBER -> VirtualAccountStateView(
                            title = stringResource(R.string.title_va_invalid_number),
                            subtitle = stringResource(R.string.desc_va_invalid_number),
                        )

                        VirtualAccountListError.GENERAL -> VirtualAccountStateView(
                            title = stringResource(R.string.title_va_search_failed),
                            subtitle = stringResource(R.string.desc_va_search_failed),
                            buttonText = stringResource(CoreUiR.string.try_again_button),
                            onButtonClick = virtualAccounts::retry,
                        )
                    }

                    virtualAccounts.itemCount == 0 -> VirtualAccountStateView(
                        title = stringResource(R.string.title_va_not_found),
                        subtitle = stringResource(R.string.desc_va_not_found),
                    )

                    else -> VirtualAccountList(
                        virtualAccounts = virtualAccounts,
                        onServiceClick = { onIntent(VirtualAccountListIntent.ClickService(it)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VirtualAccountList(
    virtualAccounts: LazyPagingItems<VirtualAccountListUiItem>,
    onServiceClick: (VirtualAccountService) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = Dimension.SIZE_24),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        items(
            count = virtualAccounts.itemCount,
            key = virtualAccounts.itemKey { it.key },
            contentType = virtualAccounts.itemContentType { it::class },
        ) { index ->
            when (val item = virtualAccounts[index]) {
                is VirtualAccountListUiItem.Header -> VirtualAccountGroupHeader(
                    title = item.title,
                    modifier = Modifier.padding(
                        top = if (index > 0) {
                            Dimension.SIZE_12
                        } else {
                            Dimension.SIZE_0
                        }
                    )
                )

                is VirtualAccountListUiItem.Row -> VirtualAccountServiceItem(
                    service = item.service,
                    onClick = { onServiceClick(item.service) },
                )

                null -> VirtualAccountItemCardShimmer()
            }
        }

        RenderAppend(
            items = virtualAccounts,
            onLoading = {
                VirtualAccountItemCardListShimmer(itemCount = APPEND_SHIMMER_ITEM_COUNT)
            },
            onError = { _, _ ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BsbButton(
                        text = stringResource(CoreUiR.string.try_again_button),
                        onClick = virtualAccounts::retry,
                        variant = BsbButtonVariant.TEXT,
                    )
                }
            },
        )
    }
}

private const val PREVIEW_CATEGORY_ID = "CAT_PAJAK_DAERAH"
private const val PREVIEW_CATEGORY_NAME = "Pajak Daerah"

private fun previewService(
    serviceCode: String,
    name: String,
    prefixCode: String,
    categoryId: String = PREVIEW_CATEGORY_ID,
    categoryName: String = PREVIEW_CATEGORY_NAME,
) = VirtualAccountService(
    serviceCode = serviceCode,
    name = name,
    categoryId = categoryId,
    categoryName = categoryName,
    logoUrl = "",
    format = VirtualAccountFormat(
        prefixCode = prefixCode,
        fullNumberLengths = listOf(15),
        subscriberNumberMinLength = 10,
        subscriberNumberMaxLength = 10,
        stripPrefixOnceOnly = true,
        inputHint = "",
    ),
    billingModeHint = "FIXED",
    minAmount = null,
    maxAmount = null,
)

private val previewCategoryRows: List<VirtualAccountListUiItem> = listOf(
    previewService("VA_PAJAK_BELITUNG", "Pajak Daerah Belitung", "90532"),
    previewService("VA_PBB_PALEMBANG", "PBB-Palembang", "90458"),
    previewService("VA_BPHTB_PALEMBANG", "BPHTB-Palembang", "90040"),
    previewService("VA_PBB_LUBUKLINGGAU", "PBB-Lubuklinggau", "90119"),
    previewService("VA_PBB_OGAN_ILIR", "PBB-OGAN ILIR", "90100"),
).map { VirtualAccountListUiItem.Row(it) }

private val previewGroupedItems: List<VirtualAccountListUiItem> = listOf(
    VirtualAccountListUiItem.Header(PREVIEW_CATEGORY_ID, PREVIEW_CATEGORY_NAME, "VA_PBB_PALEMBANG"),
    VirtualAccountListUiItem.Row(previewService("VA_PBB_PALEMBANG", "PBB-Palembang", "90458")),
    VirtualAccountListUiItem.Row(previewService("VA_BPHTB_PALEMBANG", "BPHTB-Palembang", "90040")),
    VirtualAccountListUiItem.Header("CAT_PDAM", "PDAM", "VA_PDAM_PALEMBANG"),
    VirtualAccountListUiItem.Row(
        previewService(
            "VA_PDAM_PALEMBANG",
            "PDAM Tirta Musi Palembang",
            "93001",
            "CAT_PDAM",
            "PDAM"
        )
    ),
)

private val previewCategoryState = VirtualAccountListState(
    isInitialized = true,
    categoryId = PREVIEW_CATEGORY_ID,
    categoryName = PREVIEW_CATEGORY_NAME,
)

private fun previewSearchState(query: String) = VirtualAccountListState(
    isInitialized = true,
    query = query,
    keyword = query,
)

@Composable
private fun previewPagingItems(
    items: List<VirtualAccountListUiItem> = emptyList(),
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
    append: LoadState = LoadState.NotLoading(endOfPaginationReached = true),
): LazyPagingItems<VirtualAccountListUiItem> = remember(items, refresh, append) {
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

@Composable
private fun VirtualAccountListPreview(
    state: VirtualAccountListState,
    virtualAccounts: LazyPagingItems<VirtualAccountListUiItem>,
) {
    VirtualAccountListScreen(state = state, virtualAccounts = virtualAccounts, onIntent = {})
}

@Preview(name = "Category - first load", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListCategoryLoadingPreview() {
    VirtualAccountListPreview(
        state = previewCategoryState,
        virtualAccounts = previewPagingItems(refresh = LoadState.Loading),
    )
}

@Preview(name = "Category - results", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListCategoryPreview() {
    VirtualAccountListPreview(
        state = previewCategoryState,
        virtualAccounts = previewPagingItems(items = previewCategoryRows),
    )
}

@Preview(name = "Category - loading more", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListAppendLoadingPreview() {
    VirtualAccountListPreview(
        state = previewCategoryState,
        virtualAccounts = previewPagingItems(
            items = previewCategoryRows,
            append = LoadState.Loading
        ),
    )
}

@Preview(name = "Category - load more failed", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListAppendErrorPreview() {
    VirtualAccountListPreview(
        state = previewCategoryState,
        virtualAccounts = previewPagingItems(
            items = previewCategoryRows,
            append = LoadState.Error(IllegalStateException("Preview")),
        ),
    )
}

@Preview(name = "Search - prompt", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListSearchPromptPreview() {
    VirtualAccountListPreview(
        state = VirtualAccountListState(isInitialized = true),
        virtualAccounts = previewPagingItems(),
    )
}

@Preview(name = "Search - loading", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListSearchLoadingPreview() {
    VirtualAccountListPreview(
        state = previewSearchState("Palembang"),
        virtualAccounts = previewPagingItems(refresh = LoadState.Loading),
    )
}

@Preview(name = "Search - grouped results", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListSearchResultsPreview() {
    VirtualAccountListPreview(
        state = previewSearchState("Palembang"),
        virtualAccounts = previewPagingItems(items = previewGroupedItems),
    )
}

@Preview(name = "Search - not found", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListNotFoundPreview() {
    VirtualAccountListPreview(
        state = previewSearchState("00000"),
        virtualAccounts = previewPagingItems(
            refresh = LoadState.NotLoading(endOfPaginationReached = true),
        ),
    )
}

@Preview(name = "Search - invalid VA number", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListInvalidNumberPreview() {
    VirtualAccountListPreview(
        state = previewSearchState("905328000O123456"),
        virtualAccounts = previewPagingItems(
            refresh = LoadState.Error(
                ApiException(httpStatusCode = 400, code = VirtualAccountErrorCode.INVALID_VA_NUMBER)
            ),
        ),
    )
}

@Preview(name = "Search - failed", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountListSearchFailedPreview() {
    VirtualAccountListPreview(
        state = previewSearchState("Palembang"),
        virtualAccounts = previewPagingItems(refresh = LoadState.Error(IllegalStateException("Preview"))),
    )
}

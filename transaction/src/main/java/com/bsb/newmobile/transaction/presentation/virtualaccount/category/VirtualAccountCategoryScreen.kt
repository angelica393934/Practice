package com.bsb.newmobile.transaction.presentation.virtualaccount.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.components.VirtualAccountCategoryItem
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.components.VirtualAccountCategoryItemShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.components.VirtualAccountHeaderShimmer
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.components.VirtualAccountQuickActionCard
import com.bsb.newmobile.transaction.presentation.virtualaccount.category.components.VirtualAccountSearchBar
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountStateView
import com.bsb.newmobile.coreui.R as CoreUiR

private const val GRID_COLUMNS = 4
private const val SHIMMER_ITEM_COUNT = 11

@Composable
fun VirtualAccountCategoryRoute(
    onNavigateBack: () -> Unit,
    onNavigateToRecentTransactions: () -> Unit,
    onNavigateToSavedList: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory: (VirtualAccountCategory) -> Unit,
    viewModel: VirtualAccountCategoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VirtualAccountCategoryEffect.NavigateBack -> onNavigateBack()
                VirtualAccountCategoryEffect.NavigateToRecentTransactions -> onNavigateToRecentTransactions()
                VirtualAccountCategoryEffect.NavigateToSavedList -> onNavigateToSavedList()
                VirtualAccountCategoryEffect.NavigateToSearch -> onNavigateToSearch()
                is VirtualAccountCategoryEffect.NavigateToCategory -> onNavigateToCategory(effect.category)
            }
        }
    }

    VirtualAccountCategoryScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun VirtualAccountCategoryScreen(
    state: VirtualAccountCategoryState,
    onIntent: (VirtualAccountCategoryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_virtual_account),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(VirtualAccountCategoryIntent.ClickBack) },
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
            if (state.isLoading) {
                VirtualAccountHeaderShimmer()
            } else {
                VirtualAccountHeader(onIntent = onIntent)
            }

            when {
                state.isLoading -> CategoryGridShimmer()
                state.isFailedState -> VirtualAccountStateView(
                    title = stringResource(R.string.title_va_category_failed_load),
                    subtitle = stringResource(R.string.desc_va_category_failed_load),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    buttonText = stringResource(CoreUiR.string.try_again_button),
                    buttonVariant = BsbButtonVariant.SECONDARY,
                    onButtonClick = { onIntent(VirtualAccountCategoryIntent.LoadCategories) },
                )

                else -> CategoryGrid(
                    categories = state.categories,
                    onCategoryClick = { onIntent(VirtualAccountCategoryIntent.ClickCategory(it)) },
                )
            }
        }
    }
}

@Composable
private fun VirtualAccountHeader(onIntent: (VirtualAccountCategoryIntent) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)) {
            VirtualAccountQuickActionCard(
                title = stringResource(R.string.label_va_recent_transactions),
                iconRes = Bsb.Icon.sys.recentTransaction,
                onClick = { onIntent(VirtualAccountCategoryIntent.ClickRecentTransactions) },
                modifier = Modifier.weight(1f),
            )
            VirtualAccountQuickActionCard(
                title = stringResource(R.string.label_va_saved_list),
                iconRes = Bsb.Icon.sys.savedList,
                onClick = { onIntent(VirtualAccountCategoryIntent.ClickSavedList) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
        VirtualAccountSearchBar(
            hint = stringResource(R.string.hint_va_search),
            onClick = { onIntent(VirtualAccountCategoryIntent.ClickSearch) },
        )
    }
}

@Composable
private fun CategoryGrid(
    categories: List<VirtualAccountCategory>,
    onCategoryClick: (VirtualAccountCategory) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        contentPadding = PaddingValues(vertical = Dimension.SIZE_24),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_24),
    ) {
        items(items = categories, key = { it.id }) { category ->
            VirtualAccountCategoryItem(
                category = category,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}

@Composable
private fun CategoryGridShimmer() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        contentPadding = PaddingValues(vertical = Dimension.SIZE_24),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_32),
        userScrollEnabled = false,
    ) {
        items(SHIMMER_ITEM_COUNT) {
            VirtualAccountCategoryItemShimmer()
        }
    }
}

private val previewCategories = listOf(
    "Pendidikan", "E-Commerce", "Pajak Daerah", "Layanan Kesehatan",
    "Tiket dan Travel", "Internet dan TV Kabel", "PDAM", "Lembaga dan Organisasi",
).mapIndexed { index, name ->
    VirtualAccountCategory(id = "CAT_$index", name = name, iconUrl = "", displayOrder = index)
}

@Preview(name = "Normal", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountCategoryScreenPreview() {
    VirtualAccountCategoryScreen(
        state = VirtualAccountCategoryState(categories = previewCategories, isLoading = false),
        onIntent = {},
    )
}

@Preview(name = "Loading", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountCategoryScreenLoadingPreview() {
    VirtualAccountCategoryScreen(
        state = VirtualAccountCategoryState(isLoading = true),
        onIntent = {},
    )
}

@Preview(name = "Error", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VirtualAccountCategoryScreenErrorPreview() {
    VirtualAccountCategoryScreen(
        state = VirtualAccountCategoryState(isLoading = false, isError = true),
        onIntent = {},
    )
}

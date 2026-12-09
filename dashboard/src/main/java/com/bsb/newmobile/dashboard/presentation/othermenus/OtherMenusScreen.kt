package com.bsb.newmobile.dashboard.presentation.othermenus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R

private const val GRID_COLUMNS = 4
private const val SECTION_ANIM_DURATION_MS = 500

@Composable
fun OtherMenusScreen(
    state: OtherMenusState,
    onIntent: (OtherMenusIntent) -> Unit,
) {
    val colors = Bsb.Color.baseColor
    val resources = LocalResources.current
    val filteredItems = remember(state.searchQuery, resources) {
        if (state.isSearching) {
            OtherMenuItem.entries
                .filter {
                    resources.getString(it.titleRes).contains(state.searchQuery, ignoreCase = true)
                }
                .distinctBy { it.titleRes }
        } else {
            null
        }
    }

    val onItemClick: (OtherMenuItem) -> Unit = { onIntent(OtherMenusIntent.ClickMenuItem(it)) }

    Scaffold(
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.lainnya_title),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = { onIntent(OtherMenusIntent.Back) },
            )
        },
        containerColor = colors.gray50,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(colors.white),
        ) {
            BsbInputField(
                value = state.query,
                onValueChange = { onIntent(OtherMenusIntent.QueryChanged(it)) },
                placeholder = stringResource(R.string.search),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_search),
                        contentDescription = null,
                        tint = colors.gray400,
                        modifier = Modifier.size(Dimension.SIZE_20),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
            )
            Box(modifier = Modifier.weight(1f)) {
                when {
                    filteredItems == null -> SectionList(
                        state = state,
                        onIntent = onIntent,
                        onItemClick = onItemClick,
                    )

                    filteredItems.isEmpty() -> EmptySearchResult(
                        onClearQuery = { onIntent(OtherMenusIntent.ClearQuery) },
                    )

                    else -> Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = Dimension.SIZE_24),
                    ) {
                        MenuGrid(items = filteredItems, onItemClick = onItemClick)
                        Spacer(modifier = Modifier.height(Dimension.SIZE_30))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionList(
    state: OtherMenusState,
    onIntent: (OtherMenusIntent) -> Unit,
    onItemClick: (OtherMenuItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimension.SIZE_24),
    ) {
        state.sections.forEach { section ->
            if (section.isExpandable) {
                ExpandableMenuSection(
                    title = stringResource(section.titleRes),
                    items = section.items,
                    expanded = section in state.expandedSections,
                    onToggle = { onIntent(OtherMenusIntent.ToggleSection(section)) },
                    onItemClick = onItemClick,
                )
            } else {
                Text(
                    text = stringResource(section.titleRes),
                    style = Bsb.Font.heading3,
                    color = Bsb.Color.baseColor.gray950,
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_20))
                MenuGrid(items = section.items, onItemClick = onItemClick)
                Spacer(modifier = Modifier.height(Dimension.SIZE_16))
            }
        }
        Spacer(modifier = Modifier.height(Dimension.SIZE_30))
    }
}

@Composable
private fun EmptySearchResult(onClearQuery: () -> Unit) {
    val colors = Bsb.Color.baseColor
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimension.SIZE_24),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_illustration_empty),
            contentDescription = null,
            modifier = Modifier
                .size(Dimension.SIZE_210)
                .align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_30))
        Text(
            text = stringResource(R.string.empty_state_message),
            style = Bsb.Font.heading3,
            color = colors.gray950,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
        Text(
            text = stringResource(R.string.empty_state_submessage),
            style = Bsb.Font.text4,
            color = colors.gray700,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MenuGrid(
    items: List<OtherMenuItem>,
    onItemClick: (OtherMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = Dimension.SIZE_16

    // Weighted rows instead of FlowRow + computed Dp width: on some densities the per-item
    // pixel rounding made 4 items + spacing exceed maxWidth, wrapping the grid to 3 columns.
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items.chunked(GRID_COLUMNS).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                rowItems.forEach { item ->
                    OtherMenuItemCell(
                        item = item,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(GRID_COLUMNS - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun OtherMenuItemCell(
    item: OtherMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor
    val title = stringResource(id = item.titleRes)
    val iconSize = Dimension.SIZE_56

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimension.SIZE_12))
            .safeClickable(onClick = onClick)
            .padding(vertical = Dimension.SIZE_4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        Box(
            modifier = Modifier.size(Dimension.SIZE_56),
            contentAlignment = Alignment.Center,
        ) {
            item.iconRes?.let { iconRes ->
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    modifier = Modifier.size(iconSize),
                )
            }
        }

        Text(
            text = title,
            style = Bsb.Font.caption3,
            color = colors.gray950,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ExpandableMenuSection(
    title: String,
    items: List<OtherMenuItem>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onItemClick: (OtherMenuItem) -> Unit,
) {
    val colors = Bsb.Color.baseColor
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(SECTION_ANIM_DURATION_MS, easing = FastOutSlowInEasing),
        label = "otherMenusSectionArrowRotation",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeClickable(onClick = onToggle)
                .padding(vertical = Dimension.SIZE_18),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = Bsb.Font.heading3,
                color = colors.gray950,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_chevron_down),
                contentDescription = null,
                tint = colors.gray400,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .rotate(arrowRotation),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = tween(SECTION_ANIM_DURATION_MS, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ) + fadeIn(
                animationSpec = tween(SECTION_ANIM_DURATION_MS, easing = LinearOutSlowInEasing),
            ),
            exit = shrinkVertically(
                animationSpec = tween(SECTION_ANIM_DURATION_MS, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(
                animationSpec = tween(SECTION_ANIM_DURATION_MS / 2, easing = FastOutLinearInEasing),
            ),
        ) {
            MenuGrid(
                items = items,
                onItemClick = onItemClick,
                modifier = Modifier.padding(vertical = Dimension.SIZE_12),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun OtherMenusScreenPreview() {
    OtherMenusScreen(
        state = OtherMenusState(
            expandedSections = setOf(
                OtherMenuSection.TOP_UP,
                OtherMenuSection.TAGIHAN
            )
        ),
        onIntent = {},
    )
}

@Preview(showBackground = true, widthDp = 320, heightDp = 640, name = "Small device")
@Composable
private fun OtherMenusScreenSmallDevicePreview() {
    OtherMenusScreen(
        state = OtherMenusState(
            expandedSections = setOf(
                OtherMenuSection.TOP_UP,
                OtherMenuSection.TAGIHAN
            )
        ),
        onIntent = {},
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "Search result")
@Composable
private fun OtherMenusScreenSearchPreview() {
    OtherMenusScreen(
        state = OtherMenusState(query = "u", searchQuery = "u"),
        onIntent = {},
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852, name = "Search empty")
@Composable
private fun OtherMenusScreenSearchEmptyPreview() {
    OtherMenusScreen(
        state = OtherMenusState(query = "xyz", searchQuery = "xyz"),
        onIntent = {},
    )
}

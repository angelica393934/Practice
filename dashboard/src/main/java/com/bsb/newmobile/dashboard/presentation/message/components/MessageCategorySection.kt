package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.molecule.chip.BsbCategoryChipRow
import com.bsb.newmobile.dashboard.presentation.message.MessageCategory

@Composable
fun MessageCategorySection(
    selectedCategory: MessageCategory,
    transferUnreadCount: Int,
    onCategorySelected: (MessageCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    BsbCategoryChipRow(
        items = MessageCategory.entries,
        selected = selectedCategory,
        label = { stringResource(it.labelRes) },
        // Pembayaran & Pembelian is still coming soon, so it has no badge
        badgeCount = { if (it == MessageCategory.TRANSFER) transferUnreadCount else 0 },
        onSelect = onCategorySelected,
        modifier = modifier,
    )
}

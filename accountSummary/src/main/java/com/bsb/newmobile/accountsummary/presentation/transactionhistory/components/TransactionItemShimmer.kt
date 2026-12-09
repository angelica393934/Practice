package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.atom.loading.BsbShimmerBox
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun TransactionDateHeaderShimmer(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Bsb.Color.baseColor.primary8)
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_12),
        contentAlignment = Alignment.CenterStart,
    ) {
        BsbShimmerBox(
            modifier = Modifier
                .width(Dimension.SIZE_100)
                .height(Dimension.SIZE_18)
        )
    }
}

@Composable
fun TransactionItemShimmer(
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_12),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            TransactionShimmerLine(startWidth = Dimension.SIZE_140, startHeight = Dimension.SIZE_16)
            TransactionShimmerLine(startWidth = Dimension.SIZE_100, startHeight = Dimension.SIZE_18)
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = Dimension.SIZE_24),
            thickness = Dimension.SIZE_1,
            color = Bsb.Color.baseColor.gray100,
        )
    }
}

@Composable
private fun TransactionShimmerLine(
    startWidth: Dp,
    startHeight: Dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BsbShimmerBox(
            modifier = Modifier
                .width(startWidth)
                .height(startHeight)
        )
        BsbShimmerBox(
            modifier = Modifier
                .width(Dimension.SIZE_80)
                .height(Dimension.SIZE_14)
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun TransactionItemShimmerPreview() {
    BsbTheme {
        Column {
            TransactionDateHeaderShimmer()
            TransactionItemShimmer()
            TransactionItemShimmer()
        }
    }
}

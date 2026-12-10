package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun TransactionDateHeader(
    dateText: String,
    modifier: Modifier = Modifier,
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Bsb.Color.BG.Brand50)
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = dateText,
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
    }
}


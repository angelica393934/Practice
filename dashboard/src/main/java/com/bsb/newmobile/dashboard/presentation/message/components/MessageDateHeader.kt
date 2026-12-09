package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun MessageDateHeader(
    dateLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Text(
        text = dateLabel,
        style = Bsb.Font.text6,
        color = colors.gray300,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.primary8)
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_15)
    )
}
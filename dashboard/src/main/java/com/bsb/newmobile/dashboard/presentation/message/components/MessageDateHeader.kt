package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun MessageDateHeader(
    dateLabel: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Bsb.Color.BG.Brand50)
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_15),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dateLabel,
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

package com.bsb.newmobile.transfer.presentation.detail.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.util.CurrencyFormatter

/** "Rp1,000,000" followed by a small superscript "00". */
@Composable
internal fun FormattedCurrencyText(
    amount: Long,
    modifier: Modifier = Modifier,
    isBold: Boolean = false,
    color: Color = Bsb.Color.Primitive.Neutral700,
    style: TextStyle = if (isBold) Bsb.Font.BodyM.Bold else Bsb.Font.BodyS.Medium,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "Rp${CurrencyFormatter.formatNumber(amount)}",
            style = style,
            color = color,
        )
        Text(
            text = "00",
            style = Bsb.Font.BodyXS.Regular.copy(
                fontSize = TextSize.SIZE_8,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            ),
            color = color,
            modifier = Modifier.padding(top = Dimension.SIZE_2),
        )
    }
}

package com.bsb.newmobile.coreui.atom.number

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.bsb.newmobile.core.utils.localeEnglish
import com.bsb.newmobile.core.utils.toStringNumber
import com.bsb.newmobile.coreui.theme.Bsb
import java.util.Locale

/** "Rp1,000,000" followed by a small superscript "00". */
@Composable
fun FormattedCurrencyText(
    amount: Long,
    modifier: Modifier = Modifier,
    prefix: String = "Rp",
    cents: String = "00",
    locale: Locale = localeEnglish,
    isBold: Boolean = false,
    style: TextStyle = if (isBold) {
                Bsb.Font.BodyS.Bold
            } else {
                Bsb.Font.BodyS.Medium
            },
    color: Color = Bsb.Color.Text.Neutral400,
    centsStyle: TextStyle = Bsb.Font.BodyXXS.Medium,
    centsColor: Color = Bsb.Color.Text.Disable300,
) {
    val formatted = amount.toDouble().toStringNumber(locale = locale, maxFractionDigit = 0)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$prefix$formatted",
            style = style,
            color = color,
        )
        if (cents.isNotEmpty()) {
            Text(
                text = cents,
                style = centsStyle,
                color = centsColor,
            )
        }
    }
}
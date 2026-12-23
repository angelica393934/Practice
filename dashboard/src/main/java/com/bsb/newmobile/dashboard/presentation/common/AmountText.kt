package com.bsb.newmobile.dashboard.presentation.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import java.util.Locale

internal fun AnnotatedString.Builder.appendRupiahWithCents(amount: Long, centsColor: Color) {
    append("Rp${String.format(Locale.US, "%,d", amount)}")
    withStyle(
        SpanStyle(
            fontSize = TextSize.SIZE_10,
            baselineShift = BaselineShift.Superscript,
            color = centsColor,
        )
    ) {
        append("00")
    }
}

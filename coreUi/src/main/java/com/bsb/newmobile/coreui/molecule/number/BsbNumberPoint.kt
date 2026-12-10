package com.bsb.newmobile.coreui.molecule.number

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension


@Composable
fun BsbNumberPoint(
    number: String,
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = number,
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Text.Neutral950,
            )
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        Text(
            text = text,
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Text.Neutral950,
            textAlign = textAlign,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbNumberedTextPreview() {
    BsbTheme {
        Column(modifier = Modifier.padding(Dimension.SIZE_16)) {
            BsbNumberPoint(number = "1.", text = "Kata Sandi dan MPIN hanya boleh digunakan oleh Nasabah yang bersangkutan.")
        }
    }
}
package com.bsb.newmobile.coreui.molecule.bullet

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbBulletPoint(
    text: String,
    modifier: Modifier = Modifier,
    startIndent: Dp = Dimension.SIZE_16,
    textAlign: TextAlign = TextAlign.Start,
) {
    val lineHeightDp = with(LocalDensity.current) {
        Bsb.Font.BodyS.Medium.lineHeight.toDp()
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.height(lineHeightDp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = Bsb.Icon.sys.point),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_4),
            )
        }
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
private fun BsbBulletPointPreview() {
    BsbTheme {
            BsbBulletPoint(text = "OTP berlaku maksimum 5 menit;")
    }
}
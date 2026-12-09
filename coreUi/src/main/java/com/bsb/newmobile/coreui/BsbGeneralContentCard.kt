package com.bsb.newmobile.coreui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize

@Composable
fun BsbGeneralContentCard(
    date: String,
    title: String,
    modifier: Modifier = Modifier,
    @DrawableRes imageResId: Int = R.drawable.bg_banner1,
    imageAspectRatio: Float = 3f
) {
    val colors = Bsb.Color.baseColor

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_10),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimension.SIZE_10)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspectRatio)
                    .clipToBounds()
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.06f
                            scaleY = 1.2f
                        },
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimension.SIZE_16),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_10)
            ) {
                Text(
                    text = date,
                    style = Bsb.Font.caption3.copy(
                        fontWeight = FontWeight.Bold
                    ),
                )

                Text(
                    text = title,
                    style = Bsb.Font.text5.copy(
                        fontSize = TextSize.SIZE_14,
                        lineHeight = TextSize.SIZE_20
                    ),
                    color = colors.gray950
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 430)
@Composable
private fun BsbGeneralContentCardPreview() {
    Surface(color = Color.White) {
        BsbGeneralContentCard(
            date = "04 November 2025",
            title = "ASN Kini Lebih Mudah Miliki Kendaraan Bermotor, Berkat Sinergi Bank Sumsel Babel dan PT Thamrin Brothers",
            modifier = Modifier.padding(Dimension.SIZE_8)
        )
    }
}

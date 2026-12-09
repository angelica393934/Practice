package com.bsb.newmobile.coreui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize

private data class BsbHorizontalGeneralContentItem(
    @DrawableRes val imageResId: Int,
    val title: String,
)

@Composable
fun BsbHorizontalGeneralContentCard(
    items: List<Pair<Int, String>>,
    modifier: Modifier = Modifier,
    imageAspectRatio: Float = 2.82f,
    onItemClick: ((Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { items.size })

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Dimension.SIZE_16),
//        pageSpacing = Dimension.SIZE_12,
    ) { page ->
        val item = items[page]

        BsbHorizontalGeneralContentCardItem(
            imageResId = item.first,
            title = item.second,
            imageAspectRatio = imageAspectRatio,
            modifier = Modifier.fillMaxWidth(),
            onClick = if (onItemClick != null) {
                { onItemClick(page) }
            } else {
                null
            }
        )
    }
}

@Composable
fun BsbHorizontalGeneralContentCardItem(
    @DrawableRes imageResId: Int,
    title: String,
    modifier: Modifier = Modifier,
    imageAspectRatio: Float = 2.82f,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_16)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(imageAspectRatio)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.safeClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x29000000),
                            Color(0xCC000000),
                        )
                    )
                )
        )

        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_20),
            style = Bsb.Font.caption2.copy(
                fontSize = TextSize.SIZE_12,
                lineHeight = TextSize.SIZE_16,
                fontWeight = FontWeight.W500
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, widthDp = 430, heightDp = 180)
@Composable
private fun BsbHorizontalGeneralContentCardPreview() {
    val items = listOf(
        Pair(
            R.drawable.bg_banner1,
            "ASN Kini Lebih Mudah Miliki Kendaraan Bermotor, Berkat Sinergi Bank Sumsel Babel dan PT Thamrin Brothers"
        ),
        Pair(
            R.drawable.bg_banner2,
            "Pemkab Muba Gandeng Bank Sumsel Babel Perkuat Sistem Pajak Daerah Digital dan Transparan"
        ),
        Pair(
            R.drawable.bg_banner3,
            "Bank Sumsel Babel Dukung Percepatan Program 3 Juta Rumah, Salurkan 269 KPR FLPP Senilai Rp43 Miliar di Sumsel dan Babel per September 2025"
        ),
    )

    Surface(color = Bsb.Color.baseColor.gray50) {
        Column(
            modifier = Modifier.padding(vertical = Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        ) {
            BsbHorizontalGeneralContentCard(items = items)
        }
    }
}
package com.bsb.newmobile.transaction.presentation.virtualaccount.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import com.bsb.newmobile.coreui.atom.loading.BsbShimmerBox
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.coreui.R as CoreUiR

private val ItemCardShape = RoundedCornerShape(Bsb.Radius.JustSmall)
private val ItemLogoShape = RoundedCornerShape(Bsb.Radius.LiteSmall)
private val ITEM_LOGO_SIZE = Dimension.SIZE_34
private const val SHIMMER_ITEM_COUNT = 9

/** A tappable card with a logo, a title, an optional subtitle and a chevron. */
@Composable
internal fun VirtualAccountItemCard(
    logoUrl: String,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    shape: Shape = ItemCardShape,
    logoSize: Dp = ITEM_LOGO_SIZE,
    titleStyle: TextStyle = Bsb.Font.BodyS.Medium,
    subtitleSpacing: Dp = Dimension.SIZE_2,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light100, shape)
            .background(Color.White)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlexibleImage(
            style = ImageConfig.Url(
                url = logoUrl,
                placeholder = R.drawable.ic_va_category_placeholder,
                contentDescription = title,
                contentScale = ContentScale.Fit,
                size = ImageSize.Fixed(logoSize, logoSize),
            ),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = titleStyle,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(subtitleSpacing))
                Text(
                    text = subtitle,
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        Icon(
            painter = painterResource(CoreUiR.drawable.ic_chevron_right_small),
            contentDescription = null,
            tint = Bsb.Color.Icons.Brand500,
            modifier = Modifier.size(Dimension.SIZE_20),
        )
    }
}

@Composable
internal fun VirtualAccountItemCardShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light200, ItemCardShape)
            .padding(Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BsbShimmerBox(modifier = Modifier.size(ITEM_LOGO_SIZE), shape = ItemLogoShape)
        Spacer(modifier = Modifier.width(Dimension.SIZE_16))
        BsbShimmerBox(
            modifier = Modifier
                .weight(1f)
                .padding(end = Dimension.SIZE_40)
                .height(Dimension.SIZE_10),
            shape = CircleShape,
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_16))
        BsbShimmerBox(
            modifier = Modifier
                .width(Dimension.SIZE_20)
                .height(Dimension.SIZE_10),
            shape = CircleShape,
        )
    }
}

@Composable
internal fun VirtualAccountItemCardListShimmer(
    modifier: Modifier = Modifier,
    itemCount: Int = SHIMMER_ITEM_COUNT,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        repeat(itemCount) { VirtualAccountItemCardShimmer() }
    }
}

@Preview(name = "With subtitle", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountItemCardPreview() {
    VirtualAccountItemCard(
        logoUrl = "",
        title = "PBB Palembang",
        subtitle = "90458",
        onClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}

@Preview(name = "Without subtitle, long title", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountItemCardTitleOnlyPreview() {
    VirtualAccountItemCard(
        logoUrl = "",
        title = "Dinas Lingkungan Hidup Kota Palembang Retribusi Pelayanan Persampahan",
        onClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}

@Preview(name = "Shimmer", showBackground = true, widthDp = 393)
@Composable
private fun VirtualAccountItemCardListShimmerPreview() {
    VirtualAccountItemCardListShimmer(
        modifier = Modifier.padding(Dimension.SIZE_16),
        itemCount = 3,
    )
}

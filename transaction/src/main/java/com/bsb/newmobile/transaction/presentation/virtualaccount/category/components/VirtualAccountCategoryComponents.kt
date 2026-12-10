package com.bsb.newmobile.transaction.presentation.virtualaccount.category.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import com.bsb.newmobile.coreui.atom.loading.BsbShimmerBox
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory

private val CATEGORY_ICON_SIZE = Dimension.SIZE_56
private val QuickActionShape = RoundedCornerShape(Dimension.SIZE_16)
private val SearchBarShape = RoundedCornerShape(Dimension.SIZE_100)

@Composable
internal fun VirtualAccountQuickActionCard(
    title: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(QuickActionShape)
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light200, QuickActionShape)
            .background(Color.White)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_8, vertical = Dimension.SIZE_10),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(Dimension.SIZE_56),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        Text(
            text = title,
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Text.Neutral950,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// The search itself lives on its own screen, this bar only opens it
@Composable
internal fun VirtualAccountSearchBar(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SearchBarShape)
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light300, SearchBarShape)
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_12, vertical = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(Bsb.Icon.sys.search),
            contentDescription = null,
            tint = Bsb.Color.Text.Neutral800,
            modifier = Modifier.size(Dimension.SIZE_20),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        Text(
            text = hint,
            style = Bsb.Font.BodyS.Regular,
            color = Bsb.Color.Text.Neutral400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun VirtualAccountCategoryItem(
    category: VirtualAccountCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Bsb.Radius.Large))
            .safeClickable(onClick = onClick)
            .padding(bottom = Dimension.SIZE_8),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The placeholder is the same Brand/50 circle, so the tile keeps its shape while loading or on failure
        FlexibleImage(
            modifier = Modifier.clip(CircleShape),
            style = ImageConfig.Url(
                url = category.iconUrl,
                placeholder = R.drawable.ic_va_category_placeholder,
                contentDescription = category.name,
                contentScale = ContentScale.Fit,
                size = ImageSize.Fixed(CATEGORY_ICON_SIZE, CATEGORY_ICON_SIZE),
            ),
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
        Text(
            text = category.name,
            style = Bsb.Font.BodyXS.Medium,
            color = Bsb.Color.Text.Neutral950,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun VirtualAccountHeaderShimmer(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)) {
            repeat(2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .border(Dimension.SIZE_1, Bsb.Color.Border.Light200, QuickActionShape)
                        .padding(horizontal = Dimension.SIZE_8, vertical = Dimension.SIZE_10),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BsbShimmerBox(modifier = Modifier.size(Dimension.SIZE_56), shape = CircleShape)
                    Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                    Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)) {
                        BsbShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimension.SIZE_10),
                            shape = CircleShape,
                        )
                        BsbShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth(SHIMMER_SHORT_LINE_FRACTION)
                                .height(Dimension.SIZE_10),
                            shape = CircleShape,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(Dimension.SIZE_1, Bsb.Color.Border.Light300, SearchBarShape)
                .padding(horizontal = Dimension.SIZE_12, vertical = Dimension.SIZE_12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BsbShimmerBox(modifier = Modifier.size(Dimension.SIZE_20), shape = CircleShape)
            Spacer(modifier = Modifier.width(Dimension.SIZE_8))
            BsbShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(SHIMMER_SEARCH_LINE_FRACTION)
                    .height(Dimension.SIZE_10),
                shape = CircleShape,
            )
        }
    }
}

@Composable
internal fun VirtualAccountCategoryItemShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BsbShimmerBox(modifier = Modifier.size(CATEGORY_ICON_SIZE), shape = CircleShape)
        Spacer(modifier = Modifier.height(Dimension.SIZE_12))
        BsbShimmerBox(
            modifier = Modifier
                .width(Dimension.SIZE_72)
                .height(Dimension.SIZE_8),
            shape = CircleShape,
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_8))
        BsbShimmerBox(
            modifier = Modifier
                .width(Dimension.SIZE_48)
                .height(Dimension.SIZE_8),
            shape = CircleShape,
        )
    }
}

private const val SHIMMER_SHORT_LINE_FRACTION = 0.6f
private const val SHIMMER_SEARCH_LINE_FRACTION = 0.7f

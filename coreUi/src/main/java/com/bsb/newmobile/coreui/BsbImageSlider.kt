package com.bsb.newmobile.coreui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun BsbImageSlider(
    imageResIds: List<Int>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    imageAspectRatio: Float = 2.9f,
    showIndicators: Boolean = true,
    onPageChanged: ((Int) -> Unit)? = null,
    onImageClick: ((Int) -> Unit)? = null
) {
    BsbImageSlider(
        itemCount = imageResIds.size,
        modifier = modifier,
        initialPage = initialPage,
        imageAspectRatio = imageAspectRatio,
        showIndicators = showIndicators,
        onPageChanged = onPageChanged,
        onImageClick = onImageClick
    ) { page ->
        Image(
            painter = painterResource(id = imageResIds[page]),
            contentDescription = "Gambar ${page + 1}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun BsbImageSlider(
    itemCount: Int,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    imageAspectRatio: Float = 2.9f,
    showIndicators: Boolean = true,
    onPageChanged: ((Int) -> Unit)? = null,
    onImageClick: ((Int) -> Unit)? = null,
    imageContent: @Composable (Int) -> Unit
) {
    if (itemCount <= 0) return

    val colors = Bsb.Color.baseColor
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, itemCount - 1),
        pageCount = { itemCount }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState, onPageChanged) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page -> onPageChanged?.invoke(page) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(imageAspectRatio)
                .clip(RoundedCornerShape(Dimension.SIZE_16))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (onImageClick != null) {
                                Modifier.safeClickable(role = Role.Button) {
                                    onImageClick(page)
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    imageContent(page)
                }
            }
        }

        if (showIndicators && itemCount > 1) {
            Row(
                modifier = Modifier.padding(top = Dimension.SIZE_11),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(itemCount) { index ->
                    Box(
                        modifier = Modifier
                            .size(Dimension.SIZE_16)
                            .safeClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Button
                            ) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                            .semantics {
                                contentDescription = "Slide ${index + 1} dari $itemCount"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimension.SIZE_8)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index) {
                                        colors.primary2
                                    } else {
                                        colors.primary7
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 430, heightDp = 950)
@Composable
private fun BsbImageSliderPreview() {
    Surface(color = Color.White) {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_40)
        ) {
            repeat(3) {
                BsbImageSlider(
                    imageResIds = listOf(
                        R.drawable.bg_banner1,
                        R.drawable.bg_banner2,
                        R.drawable.bg_banner3
                    )
                )
            }
        }
    }
}
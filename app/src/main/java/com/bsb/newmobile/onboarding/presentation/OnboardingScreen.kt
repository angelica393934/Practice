package com.bsb.newmobile.onboarding.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.R
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.image.BsbImage
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import kotlinx.coroutines.launch
import com.bsb.newmobile.coreui.R as CoreUiR

// Screen height split between the illustration area and the bottom section
private const val TOP_SECTION_WEIGHT = 0.55f
private const val BOTTOM_SECTION_WEIGHT = 0.45f

private data class OnboardingPageData(
    @DrawableRes val illustrationResId: Int,
    val title: String,
    val description: String,
    val primaryButtonText: String,
)

@Composable
fun OnboardingRoute(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingScreen(
        onNavigateToLogin = onNavigateToLogin,
        modifier = modifier,
    )
}

@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    val coroutineScope = rememberCoroutineScope()
    val illustrations = Bsb.Illustration

    val step1Title = stringResource(R.string.onboarding_step1_title)
    val step1Desc = stringResource(R.string.onboarding_step1_desc)
    val step1Btn = stringResource(R.string.onboarding_step1_btn)

    val step2Title = stringResource(R.string.onboarding_step2_title)
    val step2Desc = stringResource(R.string.onboarding_step2_desc)
    val step2Btn = stringResource(R.string.onboarding_step2_btn)

    val step3Title = stringResource(R.string.onboarding_step3_title)
    val step3Desc = stringResource(R.string.onboarding_step3_desc)
    val step3Btn = stringResource(R.string.onboarding_step3_btn)

    val step4Title = stringResource(R.string.onboarding_step4_title)
    val step4Desc = stringResource(R.string.onboarding_step4_desc)
    val step4Btn = stringResource(R.string.onboarding_btn_login)

    val pages =
        remember(illustrations, step1Title, step2Title, step3Title, step4Title) {
            listOf(
                OnboardingPageData(
                    illustrationResId = illustrations.Onboarding1,
                    title = step1Title,
                    description = step1Desc,
                    primaryButtonText = step1Btn,
                ),
                OnboardingPageData(
                    illustrationResId = illustrations.Onboarding2,
                    title = step2Title,
                    description = step2Desc,
                    primaryButtonText = step2Btn,
                ),
                OnboardingPageData(
                    illustrationResId = illustrations.Onboarding3,
                    title = step3Title,
                    description = step3Desc,
                    primaryButtonText = step3Btn,
                ),
                OnboardingPageData(
                    illustrationResId = illustrations.Onboarding4,
                    title = step4Title,
                    description = step4Desc,
                    primaryButtonText = step4Btn,
                ),
            )
        }

    val pagerState =
        rememberPagerState(
            initialPage = 0,
            pageCount = { pages.size },
        )

    // Measured header height, used so the illustration sits below the overlaid header
    val density = LocalDensity.current
    var headerHeight by remember { mutableStateOf(0.dp) }

    // Header fades out progress-based when swiping from step 3 to the final page
    val lastStepIndex = (pages.size - 2).coerceAtLeast(0)
    val rawPagePosition = pagerState.currentPage + pagerState.currentPageOffsetFraction
    val headerAlpha = (1f - (rawPagePosition - lastStepIndex)).coerceIn(0f, 1f)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Bsb.Color.baseColor.primary8),
    ) {
        BsbImage(
            imageResId = Bsb.Background.Onboarding,
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopCenter,
            modifier =
                Modifier
                    .fillMaxWidth(),
        )
        // Pager spans the whole screen so both the illustration and the bottom card slide together
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { pageIndex ->
            val pageData = pages[pageIndex]
            val isPageLast = pageIndex == pages.size - 1

            Column(modifier = Modifier.fillMaxSize()) {
                // Top section: illustration below the (overlaid) header
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(TOP_SECTION_WEIGHT)
                            .statusBarsPadding()
                            .padding(top = headerHeight)
                            .padding(Dimension.SIZE_24),
                    contentAlignment = Alignment.Center,
                ) {
                    BsbImage(
                        imageResId = pageData.illustrationResId,
                        contentDescription = pageData.title,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.85f),
                    )
                }

                // Bottom White Card: fixed share of the screen
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(BOTTOM_SECTION_WEIGHT),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Bsb.Color.baseColor.white,
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(
                                    horizontal = Dimension.SIZE_24,
                                    vertical = Dimension.SIZE_32,
                                ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Scrolls only if the text doesn't fit on small screens; button stays pinned
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = pageData.title,
                                style = Bsb.Font.heading2,
                                color = Bsb.Color.baseColor.primary2,
                                textAlign = TextAlign.Center,
                            )

                            Spacer(modifier = Modifier.height(Dimension.SIZE_20))

                            Text(
                                text = pageData.description,
                                style = Bsb.Font.text4,
                                color = Bsb.Color.baseColor.gray300,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = Dimension.SIZE_8),
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                        BsbButton(
                            text = pageData.primaryButtonText,
                            onClick = {
                                if (!isPageLast) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pageIndex + 1)
                                    }
                                } else {
                                    onNavigateToLogin()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            variant = if (isPageLast) BsbButtonVariant.SECONDARY else BsbButtonVariant.PRIMARY,
                        )
                    }
                }
            }
        }

        // Header Top Bar: Page Indicators & Skip Button, overlaid so it stays fixed while pages slide
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .onSizeChanged { headerHeight = with(density) { it.height.toDp() } }
                    .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16)
                    .alpha(headerAlpha)
                    .semantics { if (headerAlpha == 0f) hideFromAccessibility() },
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_20),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_10),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (i in 0..pages.size - 2) {
                    val isActive = i == pagerState.currentPage
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(Dimension.SIZE_4)
                                .clip(RoundedCornerShape(Dimension.SIZE_2))
                                .background(
                                    if (isActive) {
                                        Bsb.Color.baseColor.primary2
                                    } else {
                                        Bsb.Color.baseColor.primary6
                                    },
                                ),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier.safeClickable(enabled = headerAlpha > 0f && pagerState.currentPage < pages.size - 1) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pages.size - 1)
                        }
                    },
            ) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    style = Bsb.Font.button2,
                    color = Bsb.Color.baseColor.primary2,
                )
                Spacer(modifier = Modifier.width(Dimension.SIZE_4))
                Icon(
                    painter = painterResource(id = CoreUiR.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = Bsb.Color.baseColor.primary2,
                    modifier = Modifier.size(Dimension.SIZE_16),
                )
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    BsbTheme {
        OnboardingScreen(
            onNavigateToLogin = {},
        )
    }
}

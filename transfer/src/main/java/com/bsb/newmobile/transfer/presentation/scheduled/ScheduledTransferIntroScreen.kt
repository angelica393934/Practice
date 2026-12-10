package com.bsb.newmobile.transfer.presentation.scheduled

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R
private const val BACKGROUND_HEIGHT_MULTIPLIER = 3

@Composable
fun ScheduledTransferIntroScreen(
    onNavigateBack: () -> Unit,
    onScheduleNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            ScheduledTransferBottomBar(onScheduleNowClick = onScheduleNowClick)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            ScheduledTransferBackground(modifier = Modifier.matchParentSize())

            Column(modifier = Modifier.fillMaxWidth()) {
                ScheduledTransferHeader(onNavigateBack = onNavigateBack)
                ScheduledTransferIntroContent()
            }
        }
    }
}

@Composable
private fun ScheduledTransferBackground(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(id = Bsb.Background.ScheduledTransfer),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(
                    align = Alignment.Top,
                    unbounded = true
                )
                .height(Dimension.SIZE_280 * BACKGROUND_HEIGHT_MULTIPLIER)
        )
    }
}

@Composable
private fun ScheduledTransferHeader(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.statusBars.union(WindowInsets(top = Dimension.SIZE_24))
                )
                .padding(top = Dimension.SIZE_24)
                .height(Dimension.SIZE_56)
                .padding(horizontal = Dimension.SIZE_16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = Bsb.Icon.sys.chevronLeft),
                contentDescription = stringResource(R.string.action_back),
                tint = Bsb.Color.Icons.NeutralFff,
                modifier = Modifier
                    .size(Dimension.SIZE_24)
                    .safeClickable(onClick = onNavigateBack)
            )

            Text(
                text = stringResource(R.string.title_scheduled_transfer),
                style = Bsb.Font.BodyXL.SemiBold,
                color = Bsb.Color.Text.NeutralFff,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.size(Dimension.SIZE_24))
        }

        Image(
            painter = painterResource(id = Bsb.Illustration.ScheduledTransferHeader),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Dimension.SIZE_16,
                    top = Dimension.SIZE_4,
                    end = Dimension.SIZE_16
                )
                .height(Dimension.SIZE_200),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun ScheduledTransferIntroContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimension.SIZE_16)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = Dimension.SIZE_24,
                    topEnd = Dimension.SIZE_24
                )
            )
            .padding(
                horizontal = Dimension.SIZE_16 + Dimension.SIZE_4,
                vertical = Dimension.SIZE_24
            ),
        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_24)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
        ) {
            Text(
                text = stringResource(R.string.title_scheduled_transfer_intro_heading),
                style = Bsb.Font.BodyXL.Bold,
                color = Bsb.Color.Text.Neutral950
            )

            Text(
                text = stringResource(R.string.subtitle_scheduled_transfer_intro_heading),
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral600
            )
        }

        ScheduledTransferFeatureItem(
            iconRes = Bsb.Illustration.ScheduledTransferEasyPlanning,
            title = stringResource(R.string.title_feature_easy_planning),
            subtitle = stringResource(R.string.subtitle_feature_easy_planning)
        )

        ScheduledTransferFeatureItem(
            iconRes = Bsb.Illustration.ScheduledTransferFullControl,
            title = stringResource(R.string.title_feature_full_control),
            subtitle = stringResource(R.string.subtitle_feature_full_control)
        )

        ScheduledTransferFeatureItem(
            iconRes = Bsb.Illustration.ScheduledTransferNotifications,
            title = stringResource(R.string.title_feature_track_notifications),
            subtitle = stringResource(R.string.subtitle_feature_track_notifications)
        )
    }
}

@Composable
private fun ScheduledTransferFeatureItem(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(Dimension.SIZE_58),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
        ) {
            Text(
                text = title,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950
            )

            Text(
                text = subtitle,
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral600
            )
        }
    }
}

@Composable
private fun ScheduledTransferBottomBar(
    onScheduleNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_12)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.08f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(Dimension.SIZE_16)
        ) {
            BsbButton(
                text = stringResource(R.string.action_schedule_transfer_now),
                onClick = onScheduleNowClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
                variant = BsbButtonVariant.PRIMARY,
                containerBrush = Bsb.Color.GradientButton.Primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScheduledTransferIntroScreenPreview() {
    ScheduledTransferIntroScreen(
        onNavigateBack = {},
        onScheduleNowClick = {}
    )
}
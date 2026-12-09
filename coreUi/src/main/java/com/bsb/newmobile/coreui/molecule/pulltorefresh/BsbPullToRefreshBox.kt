package com.bsb.newmobile.coreui.molecule.pulltorefresh

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme

/**
 * Pull-to-refresh container whose indicator matches [com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog]:
 * a white circle with a rounded primary progress indicator. While pulling, the indicator fills with the pull distance.
 *
 * @param isRefreshing Whether a refresh is in progress.
 * @param onRefresh Called when the user pulls past the threshold.
 * @param indicatorModifier Extra modifier for the indicator, e.g. status bar padding for edge-to-edge screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BsbPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorModifier: Modifier = Modifier,
    state: PullToRefreshState = rememberPullToRefreshState(),
    content: @Composable BoxScope.() -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            BsbPullToRefreshIndicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(indicatorModifier),
            )
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BsbPullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    PullToRefreshDefaults.IndicatorBox(
        state = state,
        isRefreshing = isRefreshing,
        modifier = modifier,
        shape = CircleShape,
        containerColor = Color.White,
    ) {
        if (isRefreshing) {
            BsbRefreshProgress()
        } else {
            BsbRefreshProgress(progress = { state.distanceFraction.coerceIn(0f, 1f) })
        }
    }
}

@Composable
private fun BsbRefreshProgress(progress: (() -> Float)? = null) {
    val modifier = Modifier.size(24.dp)
    val color = Bsb.Color.baseColor.primary2
    val trackColor = Bsb.Color.baseColor.primary8
    val strokeWidth = 4.dp

    if (progress == null) {
        CircularProgressIndicator(
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
        )
    } else {
        CircularProgressIndicator(
            progress = progress,
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
        )
    }
}

@Preview
@Composable
private fun BsbRefreshProgressPreview() {
    BsbTheme {
        Box(contentAlignment = Alignment.Center) {
            BsbRefreshProgress()
        }
    }
}

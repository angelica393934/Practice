package com.bsb.newmobile.splash.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.BuildConfig
import com.bsb.newmobile.R
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.ServerErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.UpdateRequiredBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun SplashScreen(
    alpha: Animatable<Float, AnimationVector1D>,
    blocker: SplashBlocker?,
    onUpdateClick: () -> Unit,
    onRetryClick: () -> Unit,
    onQuitClick: () -> Unit = {},
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    SplashScreenContent(
        alpha = alpha.value,
    )

    when (blocker) {
        SplashBlocker.ForceUpdate -> UpdateRequiredBottomSheet(
            onPrimaryRequest = onUpdateClick,
            onDismissRequest = {},
            dismissable = false,
        )

        is SplashBlocker.Maintenance -> ServerErrorBottomSheet(
            onDismissRequest = {},
            title = stringResource(com.bsb.newmobile.coreui.R.string.maintenance_error_title),
            message = blocker.message,
            button = stringResource(com.bsb.newmobile.coreui.R.string.maintenance_error_button),
            onRetryClick = onQuitClick,
            dismissable = false,
        )

        is SplashBlocker.TokenError -> GeneralErrorBottomSheet(
            onDismissRequest = {},
            onRetryClick = onRetryClick,
            dismissable = false,
            errorCode = blocker.errorCode,
        )

        null -> Unit
    }
}

@Composable
fun SplashScreenContent(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    versionName: String = BuildConfig.VERSION_NAME,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = Bsb.Icon.sys.bsbLogo),
            contentDescription = stringResource(R.string.splash_app_title),
            modifier = Modifier
                .width(Dimension.SIZE_200)
                .alpha(alpha),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_32)
                .alpha(alpha),
        ) {
            Text(
                text = stringResource(R.string.splash_disclaimer),
                color = Bsb.Color.Text.Neutral900,
                style = Bsb.Font.BodyXS.Regular,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            Text(
                text = stringResource(R.string.splash_app_title),
                color = Bsb.Color.Text.Neutral900,
                style = Bsb.Font.BodyXS.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_4))

            Text(
                text = stringResource(R.string.splash_app_version, versionName),
                color = Bsb.Color.Text.Neutral900,
                style = Bsb.Font.BodyXS.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenPreview() {
    BsbTheme {
        SplashScreenContent()
    }
}

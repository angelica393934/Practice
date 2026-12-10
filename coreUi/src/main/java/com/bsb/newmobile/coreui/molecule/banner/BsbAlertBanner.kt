package com.bsb.newmobile.coreui.molecule.banner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbAlertBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismiss: (() -> Unit)? = null,
    backgroundColor: Color = Bsb.Color.Primitive.Secondary400,
    contentColor: Color = Color.White,
    closeIconSize: Dp = Dimension.SIZE_24,
) {
    BsbAlertBanner(
        annotatedMessage = AnnotatedString(message),
        modifier = modifier,
        title = title,
        onDismiss = onDismiss,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        closeIconSize = closeIconSize
    )
}

@Composable
fun BsbAlertBanner(
    annotatedMessage: AnnotatedString,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismiss: (() -> Unit)? = null,
    backgroundColor: Color = Bsb.Color.Primitive.Secondary400,
    contentColor: Color = Color.White,
    closeIconSize: Dp = Dimension.SIZE_24
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimension.SIZE_10))
            .background(backgroundColor)
            .padding(
                horizontal = Dimension.SIZE_16,
                vertical = Dimension.SIZE_8
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Dimension.SIZE_12)
            ) {
                if (!title.isNullOrEmpty()) {
                    Text(
                        text = title,
                        style = Bsb.Font.BodyXS.Bold,
                        color = contentColor
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                }

                Text(
                    text = annotatedMessage,
                    style = Bsb.Font.BodyXXS.Medium,
                    color = contentColor
                )
            }

            if (onDismiss != null) {
                Box(
                    modifier = Modifier
                        .size(closeIconSize)
                        .clip(RoundedCornerShape(Dimension.SIZE_4))
                        .safeClickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = stringResource(id = R.string.action_close),
                        tint = contentColor,
                        modifier = Modifier.size(closeIconSize)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbAlertBannerSingleLinePreview() {
    BsbAlertBanner(
        message = "Demi keamanan akun, buat PIN dengan 6 digit angka acak.",
        onDismiss = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun BsbAlertBannerWithTitlePreview() {
    BsbAlertBanner(
        title = "Jaga Kerahasiaan Data",
        message = "Jangan pernah membagikan PIN kepada siapapun.",
        onDismiss = {}
    )
}


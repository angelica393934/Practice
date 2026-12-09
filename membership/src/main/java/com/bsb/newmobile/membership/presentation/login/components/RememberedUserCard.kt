package com.bsb.newmobile.membership.presentation.login.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.membership.R
import com.bsb.newmobile.coreui.R as CoreUiR

/**
 * Replaces the ID Pengguna input once a user is remembered on this device.
 * [name] drives the avatar initials and falls back to [userId] when it is blank.
 */
@Composable
fun RememberedUserCard(
    name: String,
    userId: String,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = Bsb.Color.baseColor
    val shape = RoundedCornerShape(Dimension.SIZE_16)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.primary7, shape)
            .border(1.dp, colors.primary2, shape)
            .padding(start = Dimension.SIZE_12, end = Dimension.SIZE_4)
            .padding(vertical = Dimension.SIZE_8),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BsbInitialAvatar(
            name = name.ifBlank { userId },
            backgroundColor = colors.primary8,
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.login_greeting),
                style = Bsb.Font.caption2,
                color = colors.gray500,
            )
            Text(
                text = userId,
                style = Bsb.Font.text3,
                color = colors.gray950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onClearClick,
            enabled = enabled,
            modifier = Modifier.size(Dimension.SIZE_48),
        ) {
            Icon(
                painter = painterResource(id = CoreUiR.drawable.ic_clear),
                contentDescription = stringResource(id = R.string.login_remembered_user_clear),
                tint = colors.gray600,
                modifier = Modifier.size(Dimension.SIZE_24),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RememberedUserCardPreview() {
    BsbTheme {
        RememberedUserCard(
            name = "Robet Davis Chaniago",
            userId = "Robet123",
            onClearClick = {},
        )
    }
}

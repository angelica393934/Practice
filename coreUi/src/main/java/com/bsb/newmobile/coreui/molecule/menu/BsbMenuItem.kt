package com.bsb.newmobile.coreui.molecule.menu

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.switchs.BsbSwitch
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbMenuItem(
    title: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    description: String? = null,
    iconTint: Color = Bsb.Color.Primitive.Neutral500,
    iconBackground: Color = Bsb.Color.BG.Light50,
    showChevron: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_12)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(width = Dimension.SIZE_1, color = Bsb.Color.Border.Light100, shape = shape)
            .background(Bsb.Color.BG.LightFff)
            .then(
                if (onClick != null) {
                    Modifier.safeClickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_36)
                .background(iconBackground, CircleShape)
                .padding(Dimension.SIZE_8),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(Dimension.SIZE_20)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_2)
        ) {
            Text(
                text = title,
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Primitive.LegacyBlack1A,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            description?.let {
                Text(
                    text = it,
                    style = Bsb.Font.BodyXXS.Medium,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when {
            trailingContent != null -> trailingContent()
            showChevron -> Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right_small),
                contentDescription = null,
                tint = Bsb.Color.Primitive.LegacyGray666,
                modifier = Modifier.size(Dimension.SIZE_20)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbMenuItemPreview() {
    BsbTheme {
        Surface {
            Column(
                modifier = Modifier.padding(Dimension.SIZE_24),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
            ) {
                BsbMenuItem(
                    title = stringResource(R.string.preview_menu_item_about),
                    iconRes = R.drawable.ic_info,
                    onClick = {}
                )
                BsbMenuItem(
                    title = stringResource(R.string.preview_menu_item_biometric),
                    iconRes = R.drawable.ic_biometric,
                    trailingContent = {
                        BsbSwitch(
                            checked = false,
                            onCheckedChange = {},
                            width = Dimension.SIZE_54,
                            height = Dimension.SIZE_32,
                            thumbSize = Dimension.SIZE_24,
                            thumbPadding = Dimension.SIZE_4
                        )
                    }
                )
                BsbMenuItem(
                    title = stringResource(R.string.preview_menu_item_biometric_active),
                    description = stringResource(R.string.preview_menu_item_biometric_description),
                    iconRes = R.drawable.ic_biometric,
                    trailingContent = {
                        BsbSwitch(
                            checked = true,
                            onCheckedChange = {},
                            width = Dimension.SIZE_54,
                            height = Dimension.SIZE_32,
                            thumbSize = Dimension.SIZE_24,
                            thumbPadding = Dimension.SIZE_4
                        )
                    }
                )
            }
        }
    }
}
package com.bsb.newmobile.coreui.molecule.card

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconRes: Int? = null,
    @DrawableRes trailingIconRes: Int? = R.drawable.ic_chevron_right,
    containerColor: Color = Bsb.Color.baseColor.primary8,
    contentColor: Color = Bsb.Color.baseColor.primary2,
    iconSize: Dp = Dimension.SIZE_24,
    trailingIconSize: Dp = Dimension.SIZE_28,
    cornerRadius: Dp = Dimension.SIZE_20,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .safeClickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Dimension.SIZE_20, vertical = Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(Dimension.SIZE_16))
            } else if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(id = leadingIconRes),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize),
                )
                Spacer(modifier = Modifier.width(Dimension.SIZE_20))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = Bsb.Font.text3,
                    color = contentColor,
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_4))
                Text(
                    text = subtitle,
                    style = Bsb.Font.text6,
                    color = contentColor,
                )
            }
        }

        if (trailingIconRes != null) {
            Spacer(modifier = Modifier.width(Dimension.SIZE_8))
            Icon(
                painter = painterResource(id = trailingIconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(trailingIconSize),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbActionCardPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)) {
            BsbActionCard(
                title = "Contact Center",
                subtitle = "1500711",
                leadingIconRes = R.drawable.ic_headset,
                onClick = {},
            )
            BsbActionCard(
                title = "Email",
                subtitle = "contactcenter@banksumselbabel.com",
                leadingIconRes = R.drawable.ic_mail,
                onClick = {},
            )
        }
    }
}

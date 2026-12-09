package com.bsb.newmobile.membership.presentation.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.image.BsbInitialAvatar
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.membership.R

@Composable
fun ProfileHeaderCard(
    name: String,
    phoneNumber: String,
    photoUrl: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Bsb.Color.baseColor
    val cardShape = RoundedCornerShape(Dimension.SIZE_20)

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = Bsb.Icon.sys.profileBottomColor),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(Dimension.SIZE_38)
                .clip(
                    RoundedCornerShape(
                        bottomStart = Dimension.SIZE_20,
                        bottomEnd = Dimension.SIZE_20
                    )
                ),
            contentScale = ContentScale.FillBounds
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimension.SIZE_10)
                .defaultMinSize(minHeight = Dimension.SIZE_82)
                .dropShadow(
                    shape = cardShape,
                    shadow = Shadow(
                        radius = Dimension.SIZE_6,
                        spread = Dimension.SIZE_0,
                        color = colors.gray400,
                        alpha = 0.15f,
                        offset = DpOffset(x = Dimension.SIZE_0, y = Dimension.SIZE_2)
                    )
                )
                .background(colors.white, cardShape)
                .padding(Dimension.SIZE_16),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_10),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BsbInitialAvatar(
                name = name,
                size = Dimension.SIZE_50
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
            ) {
                Text(
                    text = name,
                    style = Bsb.Font.text3,
                    color = colors.gray950,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = phoneNumber,
                    style = Bsb.Font.caption2,
                    color = colors.gray400
                )
            }

            Box(
                modifier = Modifier
                    .size(Dimension.SIZE_36)
                    .clip(CircleShape)
                    .background(colors.gray50)
                    .safeClickable(role = Role.Button, onClick = onEditClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.editNew),
                    contentDescription = stringResource(R.string.profile_action_edit),
                    tint = colors.gray800,
                    modifier = Modifier.size(Dimension.SIZE_18)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileHeaderCardPreview() {
    BsbTheme {
        ProfileHeaderCard(
            name = stringResource(R.string.preview_profile_name),
            phoneNumber = stringResource(R.string.preview_profile_phone_number),
            photoUrl = "",
            onEditClick = {},
            modifier = Modifier.padding(Dimension.SIZE_24)
        )
    }
}
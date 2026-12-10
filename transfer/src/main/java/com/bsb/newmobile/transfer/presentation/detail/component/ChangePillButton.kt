package com.bsb.newmobile.transfer.presentation.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R

/** The rounded "Ubah" pill used on the transfer detail cards. */
@Composable
internal fun ChangePillButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Dimension.SIZE_100))
            .border(
                Dimension.SIZE_1,
                Bsb.Color.Border.Brand500,
                RoundedCornerShape(Dimension.SIZE_100)
            )
            .background(Bsb.Color.BG.Brand50)
            .safeClickable { onClick() }
            .padding(
                horizontal = Dimension.SIZE_14,
                vertical = Dimension.SIZE_10
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.action_change),
            style = Bsb.Font.BodyXS.Bold,
            color = Bsb.Color.Text.Brand500,
        )
    }
}

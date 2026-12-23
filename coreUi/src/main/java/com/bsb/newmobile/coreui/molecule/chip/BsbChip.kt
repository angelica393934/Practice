package com.bsb.newmobile.coreui.molecule.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.badge.BsbCountBadge
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_100)

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) Bsb.Color.BG.Brand50 else Bsb.Color.BG.LightFff)
            .border(
                Dimension.SIZE_1,
                if (selected) Bsb.Color.Border.Brand500 else Bsb.Color.Primitive.LegacySparklingSilver,
                shape,
            )
            .safeClickable(
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_10),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = Bsb.Font.BodyXS.Bold,
                color = if (selected) Bsb.Color.Text.Brand500 else Bsb.Color.Primitive.LegacyGray4D,
            )
            BsbCountBadge(count = badgeCount)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbChipPreview() {
    Surface {
        Row(
            modifier = Modifier.padding(Dimension.SIZE_16),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            BsbChip(text = "Transfer", selected = true, onClick = {}, badgeCount = 12)
            BsbChip(text = "Pembayaran & Pembelian", selected = false, onClick = {}, badgeCount = 4)
        }
    }
}
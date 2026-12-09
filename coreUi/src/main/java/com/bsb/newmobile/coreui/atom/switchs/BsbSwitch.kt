package com.bsb.newmobile.coreui.atom.switchs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = Dimension.SIZE_80,
    height: Dp = Dimension.SIZE_48,
    thumbSize: Dp = Dimension.SIZE_36,
    thumbPadding: Dp = Dimension.SIZE_6,
) {
    val colors = Bsb.Color.baseColor
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.primary7 else colors.gray100,
        label = "BsbSwitchTrackColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.primary2 else colors.gray300,
        label = "BsbSwitchThumbColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) (width - thumbSize - thumbPadding) else thumbPadding,
        label = "BsbSwitchThumbOffset"
    )

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(RoundedCornerShape(Dimension.SIZE_100))
            .background(trackColor)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .background(thumbColor, CircleShape)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbSwitchPreview() {
    Surface {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_24),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_24)
        ) {
            BsbSwitch(checked = false, onCheckedChange = {})
            BsbSwitch(checked = true, onCheckedChange = {})
            BsbSwitch(
                checked = false,
                onCheckedChange = {},
                width = Dimension.SIZE_54,
                height = Dimension.SIZE_32,
                thumbSize = Dimension.SIZE_24,
                thumbPadding = Dimension.SIZE_4
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun BsbSwitchInteractivePreview() {
    var firstChecked by remember { mutableStateOf(false) }
    var secondChecked by remember { mutableStateOf(true) }

    Surface {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_24),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_24)
        ) {
            BsbSwitch(
                checked = firstChecked,
                onCheckedChange = { firstChecked = it }
            )

            BsbSwitch(
                checked = secondChecked,
                onCheckedChange = { secondChecked = it }
            )
        }
    }
}

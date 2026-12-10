package com.bsb.newmobile.coreui.atom.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    textStyle: TextStyle = Bsb.Font.BodyXS.Bold,
    enabled: Boolean = true,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
) {
    val shape = RoundedCornerShape(Dimension.SIZE_6)

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        verticalAlignment = verticalAlignment,
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_20)
                .clip(shape)
                .background(if (checked) Bsb.Color.Primitive.Secondary300 else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (checked) Bsb.Color.Border.Secondary500 else Bsb.Color.Border.Light400,
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(Dimension.SIZE_14),
                    tint = Bsb.Color.Icons.NeutralFff
                )
            }
        }

        if (text != null) {
            Spacer(modifier = Modifier.width(Dimension.SIZE_8))

            Text(
                text = text,
                style = textStyle,
                color = if (checked) Bsb.Color.Text.Neutral900 else Bsb.Color.Text.Neutral400,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbCheckboxPreview() {
    var checked by remember { mutableStateOf(true) }

    Surface {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_24),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
        ) {
            BsbCheckbox(checked = false, onCheckedChange = {})
            BsbCheckbox(
                checked = checked,
                onCheckedChange = { checked = it },
                text = "Saya telah membaca dan menyetujui syarat dan ketentuan"
            )
            BsbCheckbox(checked = true, onCheckedChange = {}, text = "Disabled", enabled = false)
        }
    }
}

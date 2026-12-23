package com.bsb.newmobile.coreui.atom.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbChangeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(Dimension.SIZE_100),
    containerColor: Color = Bsb.Color.BG.Brand50,
    contentColor: Color = Bsb.Color.Text.Brand500,
    borderColor: Color = Bsb.Color.Border.Brand500,
    textButton : String = stringResource(R.string.action_change),
    textStyle: TextStyle = Bsb.Font.BodyS.Bold,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor, shape)
            .border(Dimension.SIZE_1, borderColor, shape)
            .safeClickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Dimension.SIZE_14, vertical = Dimension.SIZE_8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = textButton,
            style = textStyle,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbChangeButtonPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        BsbChangeButton(
            onClick = {},
        )
    }
}
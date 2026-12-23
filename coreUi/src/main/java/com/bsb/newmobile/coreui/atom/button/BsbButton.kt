package com.bsb.newmobile.coreui.atom.button

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

enum class BsbButtonVariant {
    PRIMARY,
    SECONDARY,
    OUTLINED,
    TEXT,
    DANGER
}

@Composable
fun BsbButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: BsbButtonVariant = BsbButtonVariant.PRIMARY,
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    @DrawableRes leadingIconRes: Int? = null,
    @DrawableRes trailingIconRes: Int? = null,
    shape: Shape = RoundedCornerShape(Dimension.SIZE_100),
    minHeight: Dp = Dimension.SIZE_50,
    iconSize: Dp = Dimension.SIZE_24,
    iconSpacing: Dp = Dimension.SIZE_10,
    iconTint: Color? = null,
    textStyle: TextStyle = Bsb.Font.BodyS.Bold,
    maxLines: Int = 1,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = Dimension.SIZE_24,
        vertical = Dimension.SIZE_12
    ),
    containerBrush: Brush? = null
) {
    val containerColor: Color
    val contentColor: Color
    val disabledContainerColor: Color
    val disabledContentColor: Color
    var borderStroke: BorderStroke? = null

    when (variant) {
        BsbButtonVariant.PRIMARY -> {
            containerColor = Bsb.Color.BG.Brand500
            contentColor = Bsb.Color.Text.NeutralFff
            disabledContainerColor = Bsb.Color.BG.Light100
            disabledContentColor = Bsb.Color.Text.Neutral400
        }
        BsbButtonVariant.SECONDARY -> {
            containerColor = Bsb.Color.BG.Brand100
            contentColor = Bsb.Color.Primitive.LegacyPrimary1
            disabledContainerColor = Bsb.Color.BG.Light100
            disabledContentColor = Bsb.Color.Text.Neutral400
        }
        BsbButtonVariant.OUTLINED -> {
            containerColor = Color.Transparent
            contentColor = Bsb.Color.Text.Neutral950
            disabledContainerColor = Bsb.Color.BG.Light100
            disabledContentColor = Bsb.Color.Text.Neutral400
            borderStroke = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100)
        }
        BsbButtonVariant.TEXT -> {
            containerColor = Color.Transparent
            contentColor = Bsb.Color.Primitive.LegacyPrimary1
            disabledContainerColor = Color.Transparent
            disabledContentColor = Bsb.Color.Text.Neutral400
        }
        BsbButtonVariant.DANGER -> {
            containerColor = Bsb.Color.State.Danger500
            contentColor = Bsb.Color.Text.NeutralFff
            disabledContainerColor = Bsb.Color.BG.Light100
            disabledContentColor = Bsb.Color.Text.Neutral400
        }
    }

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = if (containerBrush != null) Color.Transparent else containerColor,
        contentColor = contentColor,
        disabledContainerColor = disabledContainerColor,
        disabledContentColor = disabledContentColor
    )

    val gradientModifier = if (enabled && containerBrush != null) {
        Modifier.background(brush = containerBrush, shape = shape)
    } else {
        Modifier
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .then(gradientModifier),
        enabled = enabled,
        shape = shape,
        colors = buttonColors,
        border = if (enabled) borderStroke else null,
        contentPadding = contentPadding,
    ) {
        Row(
            modifier = Modifier.then(if (horizontalArrangement == Arrangement.Start) Modifier.fillMaxWidth() else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = horizontalArrangement
        ) {
            val effectiveIconTint = if (enabled) (iconTint ?: Color.Unspecified) else disabledContentColor

            if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(id = leadingIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = effectiveIconTint
                )
                Spacer(modifier = Modifier.width(iconSpacing))
            }

            Text(
                text = text,
                style = textStyle,
                textAlign = if (horizontalArrangement == Arrangement.Start) TextAlign.Start else TextAlign.Center,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )

            if (trailingIconRes != null) {
                Spacer(modifier = Modifier.width(iconSpacing))
                Icon(
                    painter = painterResource(id = trailingIconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = effectiveIconTint
                )
            }
        }
    }
}

@Preview
@Composable
fun BsbButtonPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        Column {
            BsbButton(modifier = Modifier.defaultMinSize(minHeight = Dimension.SIZE_8), leadingIconRes = R.drawable.ic_balance, text = "ButtonPrimary", onClick = { }, variant = BsbButtonVariant.PRIMARY)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(
                text = "Gradient Primary",
                onClick = {},
                containerBrush = Bsb.Color.GradientButton.Primary
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "Disabled Primary", onClick = { }, variant = BsbButtonVariant.PRIMARY, enabled = false)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "ButtonSecondary", onClick = { }, variant = BsbButtonVariant.SECONDARY)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "ButtonOutlined", onClick = { }, variant = BsbButtonVariant.OUTLINED)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "Disabled Outlined", onClick = { }, variant = BsbButtonVariant.OUTLINED, enabled = false)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "ButtonText", onClick = { }, variant = BsbButtonVariant.TEXT)
            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
            BsbButton(text = "Disabled Text", onClick = { }, variant = BsbButtonVariant.TEXT, enabled = false)
        }
    }
}
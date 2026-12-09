package com.bsb.newmobile.coreui.molecule.keypad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbNumericKeypad(
    onNumberClick: (String) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    buttonSize: Dp = Dimension.SIZE_72,
    horizontalSpacing: Dp = Dimension.SIZE_24,
    verticalSpacing: Dp = Dimension.SIZE_16,
    showTopShadow: Boolean = true,
    bottomStartContent: (@Composable () -> Unit)? = null
) {
    val colors = Bsb.Color.baseColor
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (showTopShadow) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_8)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f)
                            )
                        )
                    )
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimension.SIZE_24),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(verticalSpacing)
            ) {
            rows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row.forEach { number ->
                        NumericKeypadButton(
                            text = number,
                            buttonSize = buttonSize,
                            enabled = isEnabled,
                            onClick = { onNumberClick(number) }
                        )
                    }
                }
            }

            // Row 4: Optional bottom-start content, 0, Backspace
            Row(
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(buttonSize),
                    contentAlignment = Alignment.Center
                ) {
                    bottomStartContent?.invoke()
                }

                // 0 Key
                NumericKeypadButton(
                    text = "0",
                    buttonSize = buttonSize,
                    enabled = isEnabled,
                    onClick = { onNumberClick("0") }
                )

                // Backspace Key
                Surface(
                    modifier = Modifier.size(buttonSize),
                    shape = CircleShape,
                    color = Color.Transparent,
                    enabled = isEnabled,
                    onClick = onDeleteClick
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_backspace),
                            contentDescription = stringResource(id = R.string.action_delete),
                            tint = colors.gray950,
                            modifier = Modifier.size(Dimension.SIZE_24)
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
private fun NumericKeypadButton(
    text: String,
    buttonSize: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Bsb.Color.baseColor

    Surface(
        modifier = modifier.size(buttonSize),
        shape = CircleShape,
        color = colors.gray50,
        shadowElevation = Dimension.SIZE_2,
        enabled = enabled,
        onClick = onClick
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                style = Bsb.Font.heading1,
                color = colors.gray950,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbNumericKeypadPreview() {
    BsbNumericKeypad(
        onNumberClick = {},
        onDeleteClick = {}
    )
}


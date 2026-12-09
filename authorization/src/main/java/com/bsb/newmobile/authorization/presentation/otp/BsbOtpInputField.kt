package com.bsb.newmobile.authorization.presentation.otp

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbOtpInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    digitCount: Int = 6,
    enabled: Boolean = true,
    isError: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    if (digitCount <= 0) return

    val colors = Bsb.Color.baseColor
    val shape = RoundedCornerShape(Dimension.SIZE_10)
    val digits = value.filter { it in '0'..'9' }.take(digitCount)
    var isFocused by remember { mutableStateOf(false) }

    var textFieldValue by remember(digits) {
        mutableStateOf(
            TextFieldValue(
                text = digits,
                selection = TextRange(digits.length),
            )
        )
    }

    LaunchedEffect(digits) {
        if (textFieldValue.text != digits) {
            textFieldValue = TextFieldValue(
                text = digits,
                selection = TextRange(digits.length),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(
                enabled = enabled,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {
                    focusRequester.requestFocus()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Selection handles render in a popup, outside drawWithContent, so hide them via colors
        CompositionLocalProvider(
            LocalTextSelectionColors provides TextSelectionColors(
                handleColor = Color.Transparent,
                backgroundColor = Color.Transparent,
            ),
        ) {
            BasicTextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    val newDigits = newValue.text.filter { it in '0'..'9' }.take(digitCount)
                    textFieldValue = newValue.copy(
                        text = newDigits,
                        selection = TextRange(newDigits.length),
                    )
                    onValueChange(newDigits)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused },
                enabled = enabled,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                textStyle = TextStyle(color = Color.Transparent),
                cursorBrush = SolidColor(Color.Transparent),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(digitCount) { index ->
                                val isFilled = index < digits.length
                                val isCurrent = isFocused && index == digits.length
                                val borderColor = when {
                                    isError -> colors.red500
                                    isFilled || isCurrent -> colors.primary2
                                    else -> colors.gray200
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .border(
                                            width = Dimension.SIZE_2,
                                            color = borderColor,
                                            shape = shape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = digits.getOrNull(index)?.toString().orEmpty(),
                                        style = Bsb.Font.heading2.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.gray950,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .drawWithContent { /* Suppress innerTextField text & cursor rendering */ },
                        ) {
                            innerTextField()
                        }
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
private fun BsbOtpInputFieldPreview() {
    BsbTheme {
        BsbOtpInputField(value = "", onValueChange = {})
    }
}

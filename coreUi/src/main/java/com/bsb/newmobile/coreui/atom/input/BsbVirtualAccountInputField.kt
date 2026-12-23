package com.bsb.newmobile.coreui.atom.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.utils.doubleBorder

/**
 * Input nomor Virtual Account: prefix (kode layanan) tampil di panel abu-abu di kiri,
 * sisanya adalah nomor pelanggan yang diketik user (hanya digit).
 *
 * @param prefix kode layanan, hanya tampil dan tidak bisa diubah.
 * @param value hanya nomor setelah prefix, tanpa prefix.
 */
@Composable
fun BsbVirtualAccountInputField(
    value: String,
    onValueChange: (String) -> Unit,
    prefix: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    maxLength: Int? = null,
    textStyle: TextStyle = if (isError) Bsb.Font.BodyS.Bold else Bsb.Font.BodyS.Medium,
    focusedBorderColor: Color = Bsb.Color.Border.Brand500,
    unfocusedBorderColor: Color = Bsb.Color.Border.Light300,
    placeholderColor: Color = Bsb.Color.Text.Neutral300,
    shape: RoundedCornerShape = RoundedCornerShape(Dimension.SIZE_100),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isDoubleBorder: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor = when {
        !enabled -> Bsb.Color.Primitive.Neutral50
        isError -> Bsb.Color.Border.Danger500
        isFocused -> focusedBorderColor
        else -> unfocusedBorderColor
    }
    val textColor = when {
        !enabled -> Bsb.Color.Text.Others200
        isError -> Bsb.Color.Text.Danger500
        else -> Bsb.Color.Text.Neutral950
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .doubleBorder(
                    border = BorderStroke(
                        width = Dimension.SIZE_2,
                        color = Bsb.Color.Border.Brand100,
                    ).takeIf { isDoubleBorder && isFocused },
                    cornerRadius = Dimension.SIZE_100,
                )
                .border(Dimension.SIZE_1, borderColor, shape)
                .height(IntrinsicSize.Min)
                .clip(shape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Panel prefix
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(Bsb.Color.BG.Light50)
                    .padding(horizontal = Dimension.SIZE_10),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = prefix,
                    style = textStyle,
                    color = textColor,
                    maxLines = 1,
                )
            }

            // Input nomor
            BasicTextField(
                value = value,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }
                    onValueChange(if (maxLength != null) digits.take(maxLength) else digits)
                },
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (focusRequester != null) Modifier.focusRequester(focusRequester)
                        else Modifier
                    ),
                enabled = enabled,
                singleLine = true,
                textStyle = textStyle.copy(color = textColor),
                cursorBrush = SolidColor(
                    if (isError) Bsb.Color.Text.Danger500 else Bsb.Color.Text.Brand500
                ),
                interactionSource = interactionSource,
                keyboardOptions = keyboardOptions.copy(keyboardType = KeyboardType.Number),
                keyboardActions = keyboardActions,
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimension.SIZE_48)
                            .padding(
                                horizontal = Dimension.SIZE_16,
                                vertical = Dimension.SIZE_16,
                            ),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                // Plus Jakarta Sans swaps "x" after a digit for "×" via calt
                                style = Bsb.Font.BodyS.Medium.copy(fontFeatureSettings = "'calt' 0"),
                                color = placeholderColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }

        if (isError && errorMessage != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = errorMessage,
                style = Bsb.Font.BodyXXS.Medium,
                color = Bsb.Color.Text.Danger500,
                textAlign = TextAlign.Start,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbVirtualAccountInputFieldPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        Column {
            BsbVirtualAccountInputField(
                value = "",
                onValueChange = {},
                prefix = "90532",
                placeholder = "Masukkan Virtual Account Anda",
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbVirtualAccountInputField(
                value = "12345678",
                onValueChange = {},
                prefix = "90532",
                placeholder = "Masukkan Virtual Account Anda",
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbVirtualAccountInputField(
                value = "12345678",
                onValueChange = {},
                prefix = "90532",
                isError = true,
                errorMessage = "Nomor Virtual Account tidak ditemukan",
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbVirtualAccountInputField(
                value = "12345678",
                onValueChange = {},
                prefix = "90532",
                enabled = false,
            )
        }
    }
}

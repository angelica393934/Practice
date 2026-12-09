package com.bsb.newmobile.coreui.atom.input

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.removeEmoji
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun BsbInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    label: String? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    isClearTextEnable: Boolean = false,
    allowEmoji: Boolean = false,
    textStyle: TextStyle = if (isError) Bsb.Font.text6 else Bsb.Font.text5,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    focusedContainerColor: Color = Color.Transparent,
    unfocusedContainerColor: Color = Color.Transparent,
    focusedBorderColor: Color = Bsb.Color.baseColor.primary2,
    unfocusedBorderColor: Color = Bsb.Color.baseColor.gray300,
    placeholderColor: Color = Bsb.Color.baseColor.gray300,
    shape: RoundedCornerShape = RoundedCornerShape(Dimension.SIZE_100),
    contentPadding: PaddingValues = PaddingValues(
        horizontal = Dimension.SIZE_20,
        vertical = Dimension.SIZE_16
    ),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                modifier = Modifier.padding(start = Dimension.SIZE_20),
                text = label,
                style = Bsb.Font.caption2,
                color = if (isError) Bsb.Color.baseColor.red500 else Bsb.Color.baseColor.gray950
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
        }

        val colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Bsb.Color.baseColor.gray950,
            unfocusedTextColor = Bsb.Color.baseColor.gray950,
            errorTextColor = Bsb.Color.baseColor.red500,
            disabledTextColor = Bsb.Color.baseColor.gray200,

            focusedContainerColor = focusedContainerColor,
            unfocusedContainerColor = unfocusedContainerColor,
            disabledContainerColor = Bsb.Color.baseColor.gray50,

            focusedBorderColor = focusedBorderColor,
            unfocusedBorderColor = unfocusedBorderColor,
            disabledBorderColor = Bsb.Color.baseColor.gray50,
            errorBorderColor = Bsb.Color.baseColor.red500,

            cursorColor = Bsb.Color.baseColor.primary2,
            errorCursorColor = Bsb.Color.baseColor.red500,
        )

        val cleanValue = if (allowEmoji) value else value.removeEmoji()

        val effectiveTrailingIcon: @Composable (() -> Unit)? =
            trailingIcon ?: if (isClearTextEnable && enabled && cleanValue.isNotEmpty()) {
                {
                    Icon(
                        painter = painterResource(id = Bsb.Icon.sys.clear),
                        contentDescription = null,
                        tint = if (isError) Bsb.Color.baseColor.red500 else Bsb.Color.baseColor.gray300,
                        modifier = Modifier
                            .size(Dimension.SIZE_20)
                            .safeClickable { onValueChange("") }
                    )
                }
            } else null

        BasicTextField(
            value = cleanValue,
            onValueChange = { newValue ->
                val filteredValue = if (allowEmoji) newValue else newValue.removeEmoji()
                onValueChange(filteredValue)
            },
            modifier = Modifier
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
            enabled = enabled,
            textStyle = textStyle.copy(
                color = when {
                    !enabled -> Bsb.Color.baseColor.gray200
                    isError -> Bsb.Color.baseColor.red500
                    else -> Bsb.Color.baseColor.gray950
                }
            ),
            cursorBrush = SolidColor(if (isError) Bsb.Color.baseColor.red500 else Bsb.Color.baseColor.primary2),
            interactionSource = interactionSource,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            decorationBox = @Composable { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = cleanValue,
                    visualTransformation = visualTransformation,
                    innerTextField = innerTextField,
                    placeholder = if (placeholder != null) {
                        {
                            Text(
                                text = placeholder,
                                // Plus Jakarta Sans swaps "x" after a digit for "×" via calt, which breaks hints like 08xxxx
                                style = Bsb.Font.text5.copy(fontFeatureSettings = "'calt' 0"),
                                color = placeholderColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else null,
                    leadingIcon = leadingIcon?.let { icon ->
                        {
                            Box(modifier = Modifier.padding(start = Dimension.SIZE_12)) {
                                icon()
                            }
                        }
                    },
                    trailingIcon = effectiveTrailingIcon?.let { icon ->
                        {
                            Box(modifier = Modifier.padding(end = Dimension.SIZE_12)) {
                                icon()
                            }
                        }
                    },
                    singleLine = singleLine,
                    enabled = enabled,
                    isError = isError,
                    interactionSource = interactionSource,
                    colors = colors,
                    contentPadding = contentPadding,
                    container = {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = isError,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = shape
                        )
                    }
                )
            }
        )

        if (isError && errorMessage != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_4))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = errorMessage,
                style = Bsb.Font.text7,
                color = Bsb.Color.baseColor.red500,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Preview
@Composable
private fun BsbInputFieldPreview() {
    Surface(modifier = Modifier.padding(Dimension.SIZE_16)) {
        Column {
            var text1 by remember { mutableStateOf("") }
            BsbInputField(
                value = text1,
                onValueChange = { text1 = it },
                placeholder = "Enter your username",
                label = "Username",
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = null,
                        modifier = Modifier.size(Dimension.SIZE_24),
                        tint = Color.Unspecified
                    )
                }
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            var text2 by remember { mutableStateOf("wrong_password") }
            BsbInputField(
                value = text2,
                onValueChange = { text2 = it },
                label = "Password",
                placeholder = "Enter your password",
                isError = true,
                errorMessage = "Incorrect password"
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbInputField(
                value = "Disabled text",
                onValueChange = { },
                label = "Disabled Field",
                enabled = false
            )
        }
    }
}

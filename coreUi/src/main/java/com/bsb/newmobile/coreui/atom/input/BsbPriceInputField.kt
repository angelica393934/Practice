package com.bsb.newmobile.coreui.atom.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.extensions.removeEmoji
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

private fun formatRupiahNumber(digits: String): String =
    digits.reversed().chunked(3).joinToString(",").reversed()

private class RupiahVisualTransformation(
    private val prefix: String,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = prefix + formatRupiahNumber(text.text)

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val originalOffset = offset.coerceIn(0, text.length)
                var transformedOffset = prefix.length
                var digitsSeen = 0

                while ((transformedOffset < formatted.length) && (digitsSeen < originalOffset)) {
                    if (formatted[transformedOffset] in '0'..'9') digitsSeen++
                    transformedOffset++
                }

                while (transformedOffset < formatted.length && formatted[transformedOffset] == ',') {
                    transformedOffset++
                }

                return transformedOffset
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset.coerceIn(0, formatted.length))
                    .count { it in '0'..'9' }
                    .coerceIn(0, text.length)
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
fun BsbPriceInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.label_input_transfer),
    minimumAmount: Long = 10_000L,
    validateMinimum: Boolean = true,
    maximumAmount: Long = 50_000_000L,
    validateMaximum: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    emphasizeLabel: Boolean = false,
    allowEmoji: Boolean = false,
    maxDigits: Int = 15,
    underlineColor: Color = Bsb.Color.Border.Light200,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    minimumErrorMessage: String = stringResource(R.string.minimum_transfer) + " " +
            stringResource(
                R.string.format_rupiah,
                formatRupiahNumber(minimumAmount.toString())
            ),
    maximumErrorMessage: String = stringResource(R.string.maximum_transfer) + " " +
            stringResource(
                R.string.format_rupiah,
                formatRupiahNumber((maximumAmount ?: 50_000_000L).toString())
            )
) {
    val digits = (if (allowEmoji) value else value.removeEmoji()).filter { it in '0'..'9' }
    val amount = digits.toLongOrNull()
    val minimumError = validateMinimum && digits.isNotEmpty() &&
            amount != null && amount < minimumAmount
    val maximumError = validateMaximum && digits.isNotEmpty() && amount != null && amount > maximumAmount
    val showError = isError || minimumError || maximumError
    val supportingText = when {
        isError -> errorMessage
        minimumError -> minimumErrorMessage
        maximumError -> maximumErrorMessage
        else -> null
    }

    val rupiahPrefix = stringResource(R.string.format_rupiah, "")
    val rupiahTransformation = remember(rupiahPrefix) {
        RupiahVisualTransformation(rupiahPrefix)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = if (emphasizeLabel) Bsb.Font.BodyS.Bold else Bsb.Font.BodyM.Regular,
            color = if (enabled) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral300
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimension.SIZE_24, bottom = Dimension.SIZE_12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
        ) {
            BasicTextField(
                value = digits,
                onValueChange = { input ->
                    val cleanInput = if (allowEmoji) input else input.removeEmoji()
                    val filtered = cleanInput.filter { it in '0'..'9' }
                        .take(maxDigits.coerceAtLeast(1))
                    val normalized = filtered.trimStart('0').ifEmpty {
                        if (filtered.isNotEmpty()) "0" else ""
                    }
                    onValueChange(normalized)
                },
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true,
                textStyle = Bsb.Font.Heading6.Bold.copy(
                    color = if (enabled) Bsb.Color.Text.Neutral950 else Bsb.Color.Text.Neutral300
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                keyboardActions = keyboardActions,
                visualTransformation = rupiahTransformation,
                cursorBrush = SolidColor(Bsb.Color.Text.Brand500),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (digits.isEmpty()) {
                            val placeholderColor = Bsb.Color.Text.Neutral300
                            val placeholderText = remember(enabled, placeholderColor, rupiahPrefix) {
                                buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = Color.Transparent
                                        )
                                    ) {
                                        append(rupiahPrefix)
                                    }
                                    withStyle(SpanStyle(color = placeholderColor)) {
                                        append("0")
                                    }
                                }
                            }
                            Text(
                                text = placeholderText,
                                style = Bsb.Font.Heading6.Bold,
                            )
                        }
                        innerTextField()
                    }
                }
            )

            if (digits.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(Dimension.SIZE_40)
                        .safeClickable(enabled = enabled) { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clear),
                        contentDescription = "Hapus nominal transfer",
                        modifier = Modifier.size(Dimension.SIZE_20),
                        tint = if (enabled) Color.Unspecified else Bsb.Color.Primitive.Neutral300
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_2)
                .background(if (showError) Bsb.Color.Icons.Danger500 else underlineColor)
        )

        if (showError && !supportingText.isNullOrEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Bsb.Color.State.Danger50)
                    .padding(horizontal = Dimension.SIZE_12, vertical = Dimension.SIZE_8),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = null,
                    modifier = Modifier.size(Dimension.SIZE_16),
                    tint = Bsb.Color.Icons.Danger500
                )
                Text(
                    text = supportingText,
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Danger500
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbPriceInputFieldPreview() {
    var emptyAmount by remember { mutableStateOf("") }
    var filledAmount by remember { mutableStateOf("1000000") }
    var invalidAmount by remember { mutableStateOf("5000") }

    Surface {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_36),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_60)
        ) {
            BsbPriceInputField(
                value = emptyAmount,
                onValueChange = { emptyAmount = it },
                emphasizeLabel = true
            )

            BsbPriceInputField(
                value = filledAmount,
                onValueChange = { filledAmount = it }
            )

            BsbPriceInputField(
                value = invalidAmount,
                onValueChange = { invalidAmount = it },
                minimumAmount = 10_000L
            )
        }
    }
}
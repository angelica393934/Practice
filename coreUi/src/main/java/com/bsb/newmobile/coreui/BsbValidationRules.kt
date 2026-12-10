package com.bsb.newmobile.coreui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

enum class BsbValidationRuleState {
    DEFAULT,
    PASSED,
    FAILED
}

data class BsbValidationRule(
    val text: String,
    val condition: (String) -> Boolean
)

/**
 * Shows a list of validation rules with their state for [value].
 *
 * @param gridCount Number of rules per row; rules fill rows left to right.
 * @param showErrors When true, rules are shown as failed even while [value] is empty
 * (e.g. after the user tried to submit an empty field).
 */
@Composable
fun BsbValidationRules(
    value: String,
    title: String,
    rules: List<BsbValidationRule>,
    onAllValid: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    gridCount: Int = 1,
    showErrors: Boolean = false,
) {
    val isAllValid = if (value.isEmpty()) false else rules.all { it.condition(value) }

    LaunchedEffect(value, isAllValid) {
        onAllValid(isAllValid)
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = Bsb.Font.BodyXS.Bold,
                color = Bsb.Color.Text.Neutral950
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_10))
        }

        rules.chunked(gridCount.coerceAtLeast(1)).forEach { rowRules ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowRules.forEach { rule ->
                    val state = when {
                        value.isEmpty() && !showErrors -> BsbValidationRuleState.DEFAULT
                        value.isNotEmpty() && rule.condition(value) -> BsbValidationRuleState.PASSED
                        else -> BsbValidationRuleState.FAILED
                    }

                    BsbValidationRuleItem(
                        text = rule.text,
                        state = state,
                        modifier = Modifier.weight(1f)
                    )
                }
                // Keep column widths consistent on a partially filled last row
                repeat(gridCount.coerceAtLeast(1) - rowRules.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(Dimension.SIZE_10))
        }
    }
}

@Composable
private fun BsbValidationRuleItem(
    text: String,
    state: BsbValidationRuleState,
    modifier: Modifier = Modifier
) {
    val (iconRes, textColor) = when (state) {
        BsbValidationRuleState.DEFAULT -> Pair(
            R.drawable.ic_rules_default,
            Bsb.Color.Text.Neutral400
        )
        BsbValidationRuleState.PASSED -> Pair(
            R.drawable.ic_rules_passed,
            Bsb.Color.Primitive.Green700
        )
        BsbValidationRuleState.FAILED -> Pair(
            R.drawable.ic_rules_failed,
            Bsb.Color.Text.Danger500
        )
    }

    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .padding(top = Dimension.SIZE_2)
                .size(Dimension.SIZE_12)
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_4))
        Text(
            text = text,
            style = Bsb.Font.BodyXS.Medium,
            color = textColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BsbValidationRulesPreview() {
    val rules = listOf(
        BsbValidationRule(
            text = "Gunakan maksimal 8 karakter",
            condition = { it.length <= 8 }
        ),
        BsbValidationRule(
            text = "Gunakan huruf besar dan kecil",
            condition = { it.any { char -> char.isUpperCase() } && it.any { char -> char.isLowerCase() } }
        ),
        BsbValidationRule(
            text = "Sertakan angka",
            condition = { it.any { char -> char.isDigit() } }
        )
    )

    Column(modifier = Modifier.padding(Dimension.SIZE_16)) {
        BsbValidationRules(
            value = "",
            title = "Aturan ID Pengguna (Default)",
            rules = rules,
            onAllValid = {}
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_24))
        BsbValidationRules(
            value = "Abc1234",
            title = "Aturan ID Pengguna (Passed)",
            rules = rules,
            onAllValid = {}
        )
        Spacer(modifier = Modifier.height(Dimension.SIZE_24))
        BsbValidationRules(
            value = "abcdefgh",
            title = "Aturan ID Pengguna (Failed)",
            rules = rules,
            onAllValid = {}
        )
    }
}

package com.bsb.newmobile.coreui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.loading.BsbShimmerBox
import com.bsb.newmobile.coreui.atom.spacer.Spacer
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

enum class BsbSavingInfoCardVariant {
    BALANCE,
    SAVING,
    COMPACT,
    ACCOUNT
}

data class BsbSavingInfoCardIcons(
    @DrawableRes val copy: Int? = null,
    @DrawableRes val visible: Int? = null,
    @DrawableRes val hidden: Int? = null,
    @DrawableRes val arrowRight: Int? = null,
    @DrawableRes val selected: Int? = null,
    @DrawableRes val decoration: Int? = null
)

@Composable
fun BsbSavingInfoCard(
    modifier: Modifier = Modifier,
    accountNumber: String,
    balance: String = "",
    variant: BsbSavingInfoCardVariant = BsbSavingInfoCardVariant.BALANCE,
    accountName: String = "",
    accountLabel: String? = null,
    accountType: String = stringResource(R.string.label_saving),
    highlighted: Boolean = false,
    balanceVisible: Boolean = true,
    isDisplayed: Boolean = true,
    selected: Boolean = false,
    showSelectButton: Boolean = true,
    isSelectable: Boolean = true,
    hiddenBalanceSymbol: String = "●●●●●●●",
    currencyPrefix: String = "Rp ",
    selectButtonText: String = stringResource(R.string.action_select_account),
    icons: BsbSavingInfoCardIcons = BsbSavingInfoCardIcons(),
    isBalanceError: Boolean = false,
    isLoading: Boolean = false,
    onRetryBalanceClick: (() -> Unit)? = null,
    onCopyClick: (() -> Unit)? = null,
    onBalanceVisibilityChange: ((Boolean) -> Unit)? = null,
    onOtherAccountsClick: (() -> Unit)? = null,
    onDetailClick: (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    onSelectAccountClick: (() -> Unit)? = null,
    bottomContent: @Composable (() -> Unit)? = null
){
    var isBalanceVisible by rememberSaveable(accountNumber, balanceVisible) {
        mutableStateOf(balanceVisible)
    }
    val accent = Bsb.Color.Border.Brand500
    val background = when {
        variant == BsbSavingInfoCardVariant.ACCOUNT && !isDisplayed -> Bsb.Color.BG.Light50
        variant == BsbSavingInfoCardVariant.SAVING -> if (selected || highlighted) Bsb.Color.BG.Brand50 else Color.White
        variant == BsbSavingInfoCardVariant.BALANCE -> Bsb.Color.Primitive.LegacyLightOrange
        highlighted -> Bsb.Color.BG.Brand100
        else -> Color.White
    }
    val border = when (variant) {
        BsbSavingInfoCardVariant.BALANCE -> null
        BsbSavingInfoCardVariant.SAVING -> BorderStroke(
            Dimension.SIZE_1,
            if (highlighted || selected) accent else Bsb.Color.Border.Light300
        )
        BsbSavingInfoCardVariant.COMPACT -> BorderStroke(
            Dimension.SIZE_1,
            if (highlighted) accent else Bsb.Color.Border.Light100
        )
        BsbSavingInfoCardVariant.ACCOUNT -> if (isDisplayed) {
            BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light300)
        } else {
            null
        }
    }
    val cardShape = RoundedCornerShape(Dimension.SIZE_20)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onCardClick != null && isSelectable) {
                    Modifier.safeClickable(role = Role.Button, onClick = onCardClick)
                } else {
                    Modifier
                }
            ),
        shape = cardShape,
        color = background,
        border = border
    ) {
        if (variant == BsbSavingInfoCardVariant.BALANCE) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_top_left_balance_card),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Image(
                    painter = painterResource(id = R.drawable.img_top_right_balance_card),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
        when (variant){
            BsbSavingInfoCardVariant.BALANCE -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (icons.decoration != null) {
                            Image(
                                painter = painterResource(id = icons.decoration),
                                contentDescription = null,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = Dimension.SIZE_16,
                                    vertical = Dimension.SIZE_12
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isLoading) {
                                BsbShimmerBox(
                                    modifier = Modifier
                                        .width(Dimension.SIZE_60)
                                        .height(Dimension.SIZE_16),
                                    baseColor = Color.White.copy(alpha = 0.3f),
                                )
                                BsbSavingInfoCardActionShimmer(
                                    textWidth = Dimension.SIZE_80,
                                    baseColor = Color.White.copy(alpha = 0.3f),
                                    iconTrailing = true,
                                )
                            } else {
                                Text(
                                    text = accountType,
                                    style = Bsb.Font.BodyS.Bold,
                                    color = Color.White
                                )
                                BsbSavingInfoCardAction(
                                    text = stringResource(R.string.other_account),
                                    iconRes = icons.arrowRight ?: R.drawable.ic_arrow_forward,
                                    iconTrailing = true,
                                    onClick = onOtherAccountsClick,
                                    textColor = Color.White,
                                    iconColor = Color.White
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimension.SIZE_16))
                            .background(Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(Dimension.SIZE_16),
                            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_6)
                        ) {
                            if (isLoading) {
                                Box(
                                    modifier = Modifier.height(Dimension.SIZE_20),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    BsbShimmerBox(
                                        modifier = Modifier
                                            .width(Dimension.SIZE_96)
                                            .height(Dimension.SIZE_10)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(R.string.label_current_balance),
                                    style = Bsb.Font.BodyXS.Medium,
                                    color = Bsb.Color.Text.Neutral800
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = Dimension.SIZE_30),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isLoading) {
                                    BsbShimmerBox(
                                        modifier = Modifier
                                            .width(Dimension.SIZE_120)
                                            .height(Dimension.SIZE_24),
                                        baseColor = Bsb.Color.BG.Light200,
                                    )
                                    BsbShimmerBox(
                                        modifier = Modifier.size(Dimension.SIZE_24),
                                        baseColor = Bsb.Color.BG.Light200,
                                    )
                                } else if (isBalanceError || onRetryBalanceClick != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "-",
                                            style = Bsb.Font.Heading6.Bold,
                                            color = Bsb.Color.Text.Neutral950,
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                                .background(Bsb.Color.BG.Brand500)
                                                .safeClickable(
                                                    role = Role.Button,
                                                    onClick = { onRetryBalanceClick?.invoke() },
                                                )
                                                .padding(
                                                    horizontal = Dimension.SIZE_12,
                                                    vertical = Dimension.SIZE_6
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_refresh),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(Dimension.SIZE_16),
                                                    tint = Color.White
                                                )
                                                Text(
                                                    text = "Coba lagi",
                                                    style = Bsb.Font.BodyXS.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                } else if (isBalanceVisible) {
                                    val separatorIndex = balance.indexOfLast { it == '.' || it == ',' }
                                    val (mainAmount, decimalPart) = if (
                                        separatorIndex != -1 &&
                                        separatorIndex == balance.length - 3 &&
                                        balance.substring(separatorIndex + 1).all { it.isDigit() }
                                    ) {
                                        balance.substring(0, separatorIndex) to balance.substring(separatorIndex + 1)
                                    } else {
                                        balance to ""
                                    }

                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = mainAmount.ifEmpty { "Rp -" },
                                            style = Bsb.Font.Heading6.Bold,
                                            color = Bsb.Color.Primitive.LegacyPrimary1,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (decimalPart.isNotEmpty()) {
                                            Text(
                                                text = decimalPart,
                                                style = Bsb.Font.BodyXS.Regular,
                                                color = Bsb.Color.Primitive.LegacyPrimary1,
                                                modifier = Modifier.padding(top = Dimension.SIZE_2)
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currencyPrefix,
                                            color = Bsb.Color.Primitive.LegacyPrimary1,
                                            style = Bsb.Font.Heading6.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        repeat(7) {
                                            Spacer(Dimension.SIZE_4)
                                            Icon(
                                                painter = painterResource(Bsb.Icon.sys.ellipseBlue),
                                                contentDescription = null,
                                                tint = Color.Unspecified
                                            )
                                        }
                                    }
                                }

                                val visibilityIcon = if (isBalanceVisible) {
                                    icons.visible ?: R.drawable.ic_visibility
                                } else {
                                    icons.hidden ?: R.drawable.ic_visibility_off
                                }
                                if (!isLoading) {
                                    Icon(
                                        painter = painterResource(id = visibilityIcon),
                                        contentDescription = if (isBalanceVisible) {
                                            stringResource(R.string.text_hide_balance)
                                        } else {
                                            stringResource(R.string.tampilkan_saldo)
                                        },
                                        modifier = Modifier
                                            .size(Dimension.SIZE_24)
                                            .safeClickable(
                                                role = Role.Button,
                                                shouldDebounce = false,
                                            ) {
                                                isBalanceVisible = !isBalanceVisible
                                                onBalanceVisibilityChange?.invoke(isBalanceVisible)
                                            },
                                        tint = Bsb.Color.Primitive.Neutral950
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isLoading) {
                                    BsbShimmerBox(
                                        modifier = Modifier
                                            .width(Dimension.SIZE_120)
                                            .height(Dimension.SIZE_12),
                                        baseColor = Bsb.Color.BG.Light200,
                                    )
                                    BsbShimmerBox(
                                        modifier = Modifier.size(Dimension.SIZE_18),
                                        baseColor = Bsb.Color.BG.Light200,
                                    )
                                } else {
                                    // Account Number
                                    Text(
                                        text = "${stringResource(R.string.label_account_number_prefix)} ${accountNumber.chunked(4).joinToString(" ")}",
                                        style = Bsb.Font.BodyXS.Medium,
                                        color = Bsb.Color.Text.Neutral800,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (onCopyClick != null) {
                                        Icon(
                                            painter = painterResource(id = Bsb.Icon.sys.copySmall),
                                            contentDescription = stringResource(R.string.action_copy),
                                            modifier = Modifier
                                                .size(Dimension.SIZE_20)
                                                .safeClickable(
                                                    role = Role.Button,
                                                    onClick = onCopyClick
                                                ),
                                            tint = Bsb.Color.Icons.Neutral800
                                        )
                                    }
                                }
                            }

                            bottomContent?.let { content ->
                                Box(modifier = Modifier.padding(top = Dimension.SIZE_4)) {
                                    content()
                                }
                            }
                        }
                    }
                }
            }

            BsbSavingInfoCardVariant.SAVING -> {
                Box(modifier = Modifier.fillMaxWidth()) {
                    BsbSavingCardDecoration(
                        decorationRes = icons.decoration ?: R.drawable.bg_saving_card_logo
                    )

                    Column(
                        modifier = Modifier.padding(Dimension.SIZE_16),
                        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12),
                    ) {
                        // Top row: Status label & Product name
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val labelText = accountLabel ?: accountName.ifBlank {
                                if (selected) {
                                    stringResource(R.string.label_primary_account)
                                } else {
                                    stringResource(R.string.label_other_account)
                                }
                            }
                            Text(
                                text = labelText,
                                style = Bsb.Font.BodyS.Bold,
                                color = Bsb.Color.Text.Neutral400,
                            )
                            Text(
                                text = accountType,
                                style = Bsb.Font.BodyS.Bold,
                                color = Bsb.Color.Text.Neutral950,
                            )
                        }

                        // Middle & Bottom row: Balance & Account info on the left, Check Icon / Choose Button on the right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
                            ) {
                                // Balance with split decimals
                                if (isBalanceVisible) {
                                    val separatorIndex = balance.indexOfLast { it == '.' || it == ',' }
                                    val (mainAmount, decimalPart) = if (
                                        separatorIndex != -1 &&
                                        separatorIndex == balance.length - 3 &&
                                        balance.substring(separatorIndex + 1).all { it.isDigit() }
                                    ) {
                                        balance.substring(0, separatorIndex) to balance.substring(separatorIndex + 1)
                                    } else {
                                        balance to ""
                                    }
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text(
                                            text = mainAmount,
                                            style = Bsb.Font.BodyM.Bold,
                                            color = Bsb.Color.Text.Neutral950,
                                        )
                                        if (decimalPart.isNotEmpty()) {
                                            Text(
                                                text = decimalPart,
                                                style = Bsb.Font.BodyXXS.Medium,
                                                color = Bsb.Color.Text.Neutral300,
                                                modifier = Modifier.padding(top = Dimension.SIZE_2),
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = Bsb.Color.Text.Neutral950)) {
                                                append(currencyPrefix)
                                            }
                                            withStyle(SpanStyle(color = Bsb.Color.Primitive.LegacyPrimary1)) {
                                                append(hiddenBalanceSymbol)
                                            }
                                        },
                                        style = Bsb.Font.BodyXL.Bold,
                                    )
                                }

                                // Account number + Copy
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                                ) {
                                    Text(
                                        text = accountNumber,
                                        style = Bsb.Font.BodyXS.Regular,
                                        color = Bsb.Color.Text.Neutral400,
                                    )
                                    if (onCopyClick != null) {
                                        val copyIcon = icons.copy ?: R.drawable.ic_copy
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Dimension.SIZE_4))
                                                .safeClickable(
                                                    role = Role.Button,
                                                    onClick = { onCopyClick.invoke() },
                                                )
                                                .padding(
                                                    horizontal = Dimension.SIZE_4,
                                                    vertical = Dimension.SIZE_2
                                                ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                                        ) {
                                            Icon(
                                                painter = painterResource(id = copyIcon),
                                                contentDescription = stringResource(R.string.action_copy),
                                                modifier = Modifier.size(Dimension.SIZE_20),
                                                tint = Bsb.Color.Icons.Neutral400,
                                            )
                                            Text(
                                                text = stringResource(R.string.action_copy),
                                                style = Bsb.Font.BodyXS.Bold,
                                                color = Bsb.Color.Text.Neutral400,
                                            )
                                        }
                                    }
                                }
                            }

                            if (showSelectButton) {
                                if (selected) {
                                    // Check Icon
                                    val selectedIcon = icons.selected ?: R.drawable.ic_check
                                    Box(
                                        modifier = Modifier
                                            .size(Dimension.SIZE_24)
                                            .background(Bsb.Color.BG.Brand500, shape = CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(id = selectedIcon),
                                            contentDescription = stringResource(R.string.label_choosen_account),
                                            modifier = Modifier.size(Dimension.SIZE_14),
                                            tint = Color.White,
                                        )
                                    }
                                } else {
                                    // Choose Button
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(Dimension.SIZE_20))
                                            .background(if (isSelectable) Bsb.Color.BG.Brand500 else Bsb.Color.BG.Light100)
                                            .safeClickable(
                                                enabled = isSelectable,
                                                role = Role.Button,
                                                onClick = {
                                                    onSelectAccountClick?.invoke()
                                                        ?: onCardClick?.invoke()
                                                },
                                            )
                                            .padding(
                                                horizontal = Dimension.SIZE_16,
                                                vertical = Dimension.SIZE_8,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = selectButtonText,
                                            style = Bsb.Font.BodyXS.Bold,
                                            color = if (isSelectable) Color.White else Bsb.Color.Text.Neutral400,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            BsbSavingInfoCardVariant.COMPACT -> {
                Column(
                    modifier = Modifier.padding(Dimension.SIZE_16),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_current_balance),
                            modifier = Modifier.weight(1f),
                            style = Bsb.Font.BodyS.Regular,
                            color = Bsb.Color.Text.Neutral950
                        )
                        Text(
                            text = accountType,
                            style = Bsb.Font.BodyM.Bold,
                            color = Bsb.Color.Primitive.LegacyPrimary1
                        )
                    }
                    Text(
                        text = balance,
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            accountName.takeIf { it.isNotBlank() },
                            accountNumber
                        ).joinToString(" - "),
                        style = Bsb.Font.BodyXS.Regular,
                        color = Bsb.Color.Primitive.Neutral700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            BsbSavingInfoCardVariant.ACCOUNT -> {
                Column(
                    modifier = Modifier.padding(Dimension.SIZE_16),
                    verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = accountName,
                            modifier = Modifier.weight(1f),
                            style = Bsb.Font.BodyM.Bold,
                            color = Bsb.Color.Text.Neutral950,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = accountType,
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Others500
                        )
                    }

                    Text(
                        text = accountNumber,
                        style = Bsb.Font.BodyM.Regular,
                        color = Bsb.Color.Text.Neutral950
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimension.SIZE_12)
                                .background(
                                    color = if (isDisplayed) Bsb.Color.Primitive.Green500 else Bsb.Color.Primitive.Secondary500,
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = if (isDisplayed) stringResource(R.string.action_show) else stringResource(R.string.action_hide),
                            style = Bsb.Font.BodyXS.Bold,
                            color = if (isDisplayed) Bsb.Color.Text.Success600 else Bsb.Color.Primitive.Secondary500
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selected && icons.selected != null) {
                            Icon(
                                painter = painterResource(id = icons.selected),
                                contentDescription = stringResource(R.string.label_choosen_account),
                                modifier = Modifier.size(Dimension.SIZE_24),
                                tint = Color.Unspecified
                            )
                        } else {
                            Box(modifier = Modifier.size(Dimension.SIZE_24))
                        }
                        BsbSavingInfoCardAction(
                            text = stringResource(R.string.action_see_detail),
                            iconRes = icons.arrowRight,
                            iconTrailing = true,
                            onClick = onDetailClick,
                            textColor = Bsb.Color.Primitive.LegacyPrimary1,
                            iconColor = Bsb.Color.Primitive.LegacyPrimary1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BsbSavingInfoCardActionShimmer(
    textWidth: Dp,
    baseColor: Color,
    iconTrailing: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!iconTrailing) {
            BsbShimmerBox(
                modifier = Modifier.size(Dimension.SIZE_20),
                baseColor = baseColor
            )
        }
        BsbShimmerBox(
            modifier = Modifier
                .width(textWidth)
                .height(Dimension.SIZE_8),
            baseColor = baseColor
        )
        if (iconTrailing) {
            BsbShimmerBox(
                modifier = Modifier.size(Dimension.SIZE_20),
                baseColor = baseColor
            )
        }
    }
}

@Composable
private fun BsbSavingInfoCardAction(
    text: String,
    @DrawableRes iconRes: Int?,
    onClick: (() -> Unit)?,
    textColor: Color,
    iconColor: Color,
    iconTrailing: Boolean = false
) {
    val actionModifier = if (onClick != null) {
        Modifier.safeClickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Row(
        modifier = actionModifier,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!iconTrailing && iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_20),
                tint = iconColor
            )
        }
        Text(
            text = text,
            style = Bsb.Font.BodyXS.Bold,
            color = textColor
        )
        if (iconTrailing && iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(Dimension.SIZE_20),
                tint = iconColor
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 430, heightDp = 1520)
@Composable
private fun BsbSavingInfoCardPreview() {
    val icons = BsbSavingInfoCardIcons(
        copy = R.drawable.ic_copy,
        visible = R.drawable.ic_visibility,
        hidden = R.drawable.ic_visibility_off,
        arrowRight = R.drawable.ic_arrow_forward,
        selected = R.drawable.ic_check_circle,
        decoration = R.drawable.bg_saving_card_logo
    )

    Surface {
        Column(
            modifier = Modifier.padding(Dimension.SIZE_16),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_24)
        ) {
            BsbSavingInfoCard(
                accountNumber = "198887777",
                balance = "Rp 1.245.000,00",
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "198887777",
                balance = "Rp 1.245.000,00",
                balanceVisible = false,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "",
                isLoading = true,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "1988877771",
                balance = "Rp1,000,000.00",
                variant = BsbSavingInfoCardVariant.SAVING,
                selected = true,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "1988877165",
                balance = "Rp21,221,112.00",
                accountType = "Giro",
                variant = BsbSavingInfoCardVariant.SAVING,
                selected = false,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "1988877154",
                balance = "Rp3,000,000.00",
                accountType = "Tabungan Berjangka",
                variant = BsbSavingInfoCardVariant.SAVING,
                selected = false,
                isSelectable = false,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "198887777",
                balance = "Rp 1.000.000,00",
                accountName = "ROBET DAVIS CHANIAGO",
                variant = BsbSavingInfoCardVariant.COMPACT,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "198887777",
                balance = "Rp 1.000.000,00",
                accountName = "ROBET DAVIS CHANIAGO",
                variant = BsbSavingInfoCardVariant.COMPACT,
                highlighted = true,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "198887777",
                accountName = "ROBERT DAVIS CHANIAGO",
                variant = BsbSavingInfoCardVariant.ACCOUNT,
                selected = true,
                icons = icons
            )

            BsbSavingInfoCard(
                accountNumber = "198887777",
                accountName = "ROBERT DAVIS CHANIAGO",
                variant = BsbSavingInfoCardVariant.ACCOUNT,
                isDisplayed = false,
                icons = icons
            )
        }
    }
}
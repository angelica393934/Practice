package com.bsb.newmobile.transaction.presentation.virtualaccount.payment.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.bsb.newmobile.core.utils.CommonUtils.copyTextToClipboard
import com.bsb.newmobile.core.utils.toAnnotatedCurrency
import com.bsb.newmobile.coreui.BsbSavingInfoCard
import com.bsb.newmobile.coreui.BsbSavingInfoCardVariant
import com.bsb.newmobile.coreui.molecule.bottomsheet.BsbBottomSheet
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.presentation.virtualaccount.input.VirtualAccountServiceLogo
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import com.bsb.newmobile.coreui.R as CoreUiR

private val CardShape = RoundedCornerShape(Dimension.SIZE_16)

/** 250000 -> "250,000", same grouping as the rest of the app. */
internal fun Long.toGroupedString(): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }
    return DecimalFormat("#,###", symbols).format(this)
}

@Composable
internal fun VirtualAccountDestinationCard(
    logoUrl: String,
    serviceName: String,
    customerName: String,
    fullVaNumber: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
    ) {
        Column(modifier = Modifier.padding(Dimension.SIZE_16)) {
            Text(
                text = stringResource(R.string.label_va_payment_destination),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_12))
            Row(verticalAlignment = Alignment.CenterVertically) {
                VirtualAccountServiceLogo(
                    logoUrl = logoUrl,
                    contentDescription = serviceName,
                    size = Dimension.SIZE_54,
                )
                Spacer(modifier = Modifier.width(Dimension.SIZE_12))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = serviceName,
                        style = Bsb.Font.BodyS.Bold,
                        color = Bsb.Color.Text.Neutral950,
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                    Text(
                        text = customerName,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                    )
                    Spacer(modifier = Modifier.height(Dimension.SIZE_1))
                    Text(
                        text = fullVaNumber,
                        style = Bsb.Font.BodyXS.Medium,
                        color = Bsb.Color.Text.Neutral400,
                    )
                }
            }
        }
    }
}

/** The amount of a FIXED bill: same look as the price field, but it can't be edited. */
@Composable
internal fun VirtualAccountFixedAmount(
    amount: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.label_va_amount),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950,
        )
        Text(
            text = "Rp ${amount.toGroupedString()}",
            style = Bsb.Font.Heading6.Bold,
            color = Bsb.Color.Text.Neutral950,
            modifier = Modifier.padding(top = Dimension.SIZE_24, bottom = Dimension.SIZE_12),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_2)
                .background(Bsb.Color.Border.Light200)
        )
    }
}

@Composable
internal fun VirtualAccountAdminFeeRow(
    adminFee: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.label_va_admin_fee),
            style = Bsb.Font.BodyS.Medium,
            color = Bsb.Color.Text.Neutral950,
            modifier = Modifier.weight(1f),
        )
        if (adminFee > 0L) {
            Text(
                text = adminFee.toAnnotatedCurrency(prefix = "Rp", fontWeight = FontWeight.W400),
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Text.Neutral400,
            )
        } else {
            Text(
                text = stringResource(CoreUiR.string.ack_label_free),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral400,
            )
        }
    }
}

@Composable
internal fun VirtualAccountErrorHint(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
    ) {
        Icon(
            painter = painterResource(id = Bsb.Icon.sys.info),
            contentDescription = null,
            tint = Bsb.Color.Icons.Danger500,
            modifier = Modifier.size(Dimension.SIZE_16),
        )
        Text(
            text = message,
            style = Bsb.Font.BodyXS.Regular,
            color = Bsb.Color.Text.Danger500,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VirtualAccountSourceAccountBottomSheet(
    accounts: List<UserAccount>,
    selectedAccount: UserAccount?,
    isLoading: Boolean,
    onSelectAccount: (UserAccount) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    BsbBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        showDragHandle = true,
        showCloseButton = true,
        onCloseClick = onDismissRequest,
        contentPadding = PaddingValues(
            start = Dimension.SIZE_24,
            end = Dimension.SIZE_24,
            bottom = Dimension.SIZE_32,
        ),
        modifier = modifier,
    ) {
        if (!isLoading && accounts.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_16),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.title_va_select_source_account),
                        textAlign = TextAlign.Start,
                        style = Bsb.Font.BodyM.Bold,
                        color = Bsb.Color.Text.Neutral950,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                items(items = accounts, key = { it.accountNumber }) { account ->
                    BsbSavingInfoCard(
                        accountNumber = account.accountNumber,
                        balance = account.formattedBalance,
                        variant = BsbSavingInfoCardVariant.SAVING,
                        accountType = account.productName,
                        accountLabel = if (account.isPrimary) {
                            stringResource(R.string.label_va_main_account)
                        } else {
                            stringResource(CoreUiR.string.label_other_saving)
                        },
                        selected = account.accountNumber == selectedAccount?.accountNumber,
                        isSelectable = account.isTransferable,
                        onCopyClick = {
                            val text = if (account.ownerName.isNotBlank()) {
                                "${account.accountNumber}\n${account.ownerName}"
                            } else {
                                account.accountNumber
                            }
                            context.copyTextToClipboard(text)
                        },
                        onSelectAccountClick = { onSelectAccount(account) },
                        onCardClick = { onSelectAccount(account) },
                    )
                }
            }
        }
    }
}
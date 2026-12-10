package com.bsb.newmobile.transaction.presentation.virtualaccount.recent.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCard
import com.bsb.newmobile.coreui.R as CoreUiR

private val TransactionCardShape = RoundedCornerShape(Bsb.Radius.Large)
private val InfoBannerShape = RoundedCornerShape(Bsb.Radius.JustSmall)
private val TRANSACTION_LOGO_SIZE = Dimension.SIZE_48

@Composable
internal fun VirtualAccountRecentTransactionsInfo(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(InfoBannerShape)
            .background(Bsb.Color.BG.Brand50)
            .padding(Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(CoreUiR.drawable.ic_info),
            contentDescription = null,
            tint = Bsb.Color.Icons.Info500,
            modifier = Modifier.size(Dimension.SIZE_16),
        )
        Spacer(modifier = Modifier.width(Dimension.SIZE_8))
        Text(
            text = text,
            style = Bsb.Font.BodyXS.Regular,
            color = Bsb.Color.Text.Info500,
        )
    }
}

@Composable
internal fun VirtualAccountTransactionItem(
    transaction: VirtualAccountTransaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VirtualAccountItemCard(
        logoUrl = transaction.logoUrl,
        title = transaction.serviceName,
        subtitle = stringResource(R.string.label_va_number, transaction.vaNumber),
        onClick = onClick,
        modifier = modifier,
        shape = TransactionCardShape,
        logoSize = TRANSACTION_LOGO_SIZE,
        titleStyle = Bsb.Font.BodyS.Bold,
        subtitleSpacing = Dimension.SIZE_1,
    )
}

@Composable
internal fun VirtualAccountNewPaymentBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(thickness = Dimension.SIZE_1, color = Bsb.Color.Border.Light100)
        BsbButton(
            text = stringResource(R.string.action_va_new_payment),
            onClick = onClick,
            variant = BsbButtonVariant.PRIMARY,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_16)
                .height(Dimension.SIZE_50),
        )
    }
}

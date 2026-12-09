package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.accountsummary.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Colors
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun TransactionFailedLoadView(
    modifier: Modifier = Modifier,
    descriptionText: String? = null,
    onRetryClick: (() -> Unit)? = null,
) {
    val colors = Bsb.Color.baseColor

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimension.SIZE_32, vertical = Dimension.SIZE_24),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = Bsb.Illustration.FailedLoad),
            modifier = Modifier.size(width = Dimension.SIZE_203, height = Dimension.SIZE_149),
            contentDescription = null,
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = stringResource(R.string.title_failed_load_transaction),
            style = Bsb.Font.heading3,
            color = colors.gray950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        Text(
            text = descriptionText ?: stringResource(R.string.desc_failed_load_transaction),
            style = Bsb.Font.text4,
            color = colors.gray400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (onRetryClick != null) {
            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            BsbButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetryClick,
                leadingIconRes = com.bsb.newmobile.coreui.R.drawable.ic_refresh,
                iconTint = Colors.White,
                variant = BsbButtonVariant.PRIMARY,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionFailedLoadViewPreview() {
    BsbTheme {
        TransactionFailedLoadView(
            onRetryClick = {},
        )
    }
}

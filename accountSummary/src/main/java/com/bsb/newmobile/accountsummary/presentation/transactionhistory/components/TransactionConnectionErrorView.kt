package com.bsb.newmobile.accountsummary.presentation.transactionhistory.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun TransactionConnectionErrorView(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_32),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = Bsb.Illustration.ConnectionError),
            contentDescription = null,
            modifier = Modifier.size(Dimension.SIZE_230),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = stringResource(R.string.connection_error_title),
            style = Bsb.Font.heading2,
            color = colors.gray950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_8))

        Text(
            text = stringResource(R.string.connection_error_desc),
            style = Bsb.Font.text4,
            color = colors.gray400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_24))

        BsbButton(
            text = stringResource(R.string.try_again_button),
            onClick = onRetryClick,
            variant = BsbButtonVariant.PRIMARY,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionConnectionErrorViewPreview() {
    BsbTheme {
        TransactionConnectionErrorView(
            onRetryClick = {},
        )
    }
}

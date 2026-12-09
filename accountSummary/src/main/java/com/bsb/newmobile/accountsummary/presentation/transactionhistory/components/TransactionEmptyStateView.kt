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
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun TransactionEmptyStateView(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.title_empty_transactions),
    description: String = stringResource(R.string.desc_empty_transactions),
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
            painter = painterResource(id = Bsb.Illustration.EmptySaved),
            contentDescription = null,
            modifier = Modifier.size(width = Dimension.SIZE_203, height = Dimension.SIZE_149),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_16))

        Text(
            text = title,
            style = Bsb.Font.heading3,
            color = colors.gray950,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(Dimension.SIZE_4))

        Text(
            text = description,
            style = Bsb.Font.text4,
            color = colors.gray400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionEmptyStateViewPreview() {
    BsbTheme {
        TransactionEmptyStateView()
    }
}

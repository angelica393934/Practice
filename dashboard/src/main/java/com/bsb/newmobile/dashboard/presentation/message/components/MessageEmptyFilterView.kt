package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun MessageEmptyFilterView(
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_10),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = Bsb.Illustration.Empty.filter),
                contentDescription = null,
                modifier = Modifier.size(
                    width = Dimension.SIZE_266,
                    height = Dimension.SIZE_195
                ),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_16))

            Text(
                text = stringResource(CoreUiR.string.title_empty_filter),
                style = Bsb.Font.heading3,
                color = colors.gray950,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Dimension.SIZE_8))

            Text(
                text = stringResource(CoreUiR.string.message_empty_filter),
                style = Bsb.Font.text4,
                color = colors.gray400,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MessageEmptyFilterViewPreview() {
    BsbTheme {
        MessageEmptyFilterView()
    }
}

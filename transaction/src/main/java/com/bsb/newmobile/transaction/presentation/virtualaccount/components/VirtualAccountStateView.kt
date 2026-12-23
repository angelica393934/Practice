package com.bsb.newmobile.transaction.presentation.virtualaccount.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.screen.stateview.BsbStateView
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.transaction.R
import com.bsb.newmobile.coreui.R as CoreUiR

/** The centered empty or error state shared by the VA screens. */
@Composable
internal fun VirtualAccountStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = Bsb.Illustration.CategoryFailedLoad,
    buttonText: String? = null,
    buttonVariant: BsbButtonVariant = BsbButtonVariant.PRIMARY,
    onButtonClick: (() -> Unit)? = null,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        BsbStateView(
            icon = icon,
            title = title,
            subtitle = subtitle,
            buttonText = buttonText,
            buttonVariant = buttonVariant,
            onButtonClick = onButtonClick,
        )
    }
}

@Preview(name = "Empty", showBackground = true, widthDp = 393, heightDp = 480)
@Composable
private fun VirtualAccountStateViewEmptyPreview() {
    VirtualAccountStateView(
        title = stringResource(R.string.title_va_recent_transactions_empty),
        subtitle = stringResource(R.string.desc_va_recent_transactions_empty),
    )
}

@Preview(name = "Error with retry", showBackground = true, widthDp = 393, heightDp = 480)
@Composable
private fun VirtualAccountStateViewErrorPreview() {
    VirtualAccountStateView(
        title = stringResource(R.string.title_va_recent_transactions_failed),
        subtitle = stringResource(R.string.desc_va_recent_transactions_failed),
        buttonText = stringResource(CoreUiR.string.try_again_button),
        onButtonClick = {},
    )
}

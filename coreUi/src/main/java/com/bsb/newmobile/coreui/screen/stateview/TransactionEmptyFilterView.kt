package com.bsb.newmobile.coreui.screen.stateview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.R
import com.bsb.newmobile.coreui.theme.Bsb

@Composable
fun TransactionEmptyFilterView(modifier: Modifier = Modifier) {
    BsbStateView(
        modifier = modifier,
        icon = Bsb.Illustration.Empty.filter,
        title = stringResource(R.string.title_empty_filter),
        subtitle = stringResource(R.string.message_empty_filter),
    )
}

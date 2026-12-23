package com.bsb.newmobile.dashboard.presentation.notification.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R

@Composable
fun MarkAllAsReadAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.safeClickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(id = Bsb.Icon.sys.doubleCheck),
            contentDescription = null,
            tint = Bsb.Color.Icons.Brand500,
            modifier = Modifier.size(Dimension.SIZE_20),
        )
        Text(
            text = stringResource(R.string.action_mark_all_as_read),
            style = Bsb.Font.BodyXS.Bold,
            color = Bsb.Color.Text.Brand500,
        )
    }
}

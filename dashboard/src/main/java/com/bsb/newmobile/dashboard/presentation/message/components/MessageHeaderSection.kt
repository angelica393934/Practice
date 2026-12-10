package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
fun MessageHeaderSection(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_20),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.title_all_messages),
            style = Bsb.Font.BodyS.Bold,
            color = Bsb.Color.Text.Neutral950
        )

        Row(
            modifier = Modifier.safeClickable(
                role = Role.Button,
                onClick = onSearchClick
            ),
            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_search),
                contentDescription = null,
                tint = Bsb.Color.Primitive.LegacyPrimary1,
                modifier = Modifier.size(Dimension.SIZE_20)
            )
            Text(
                text = stringResource(R.string.action_search_message),
                style = Bsb.Font.BodyXS.Bold,
                color = Bsb.Color.Text.Brand500
            )
        }
    }
}
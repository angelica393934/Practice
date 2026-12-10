package com.bsb.newmobile.dashboard.presentation.message.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import com.bsb.newmobile.coreui.screen.stateview.BsbStateView
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension

@Composable
fun MessageEmptyView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        BsbStateView(
            icon = Bsb.Illustration.ComingSoon,
            title =  stringResource(com.bsb.newmobile.coreui.R.string.coming_soon_title),
            subtitle = stringResource(com.bsb.newmobile.coreui.R.string.coming_soon_desc)
        )
//        Column(
//            modifier = Modifier.padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_20),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Image(
//                painter = painterResource(id = Bsb.Illustration.ComingSoon),
//                contentDescription = null,
//                modifier = Modifier.size(Dimension.SIZE_200)
//            )
//
//            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
//
//            Text(
//                text = stringResource(com.bsb.newmobile.coreui.R.string.coming_soon_title),
//                style = Bsb.Font.BodyM.Bold,
//                color = Bsb.Color.Text.Neutral950,
//                textAlign = TextAlign.Center
//            )
//
//            Spacer(modifier = Modifier.height(Dimension.SIZE_8))
//
//            Text(
//                text = stringResource(com.bsb.newmobile.coreui.R.string.coming_soon_desc),
//                style = Bsb.Font.BodyS.Regular,
//                color = Bsb.Color.Text.Neutral400,
//                textAlign = TextAlign.Center
//            )
//        }
    }
}
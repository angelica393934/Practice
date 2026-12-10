package com.bsb.newmobile.dashboard.presentation.promodetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.Promo

@Composable
fun PromoDetailScreen(
    promo: Promo?,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_promo),
                variant = BsbTopBarVariant.BRANDED,
                onCloseClick = onCloseClick,
            )
        },
        containerColor = Color.White,
    ) { innerPadding ->
        if (promo != null) {
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(
                        horizontal = Dimension.SIZE_24,
                        vertical = Dimension.SIZE_16,
                    ),
            ) {
                Text(
                    text = promo.title,
                    style = Bsb.Font.BodyM.Bold,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                Image(
                    painter = painterResource(id = promo.imageRes ?: R.drawable.sample_news_banner),
                    contentDescription = promo.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimension.SIZE_16)),
                    contentScale = ContentScale.FillWidth,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_16))

                Text(
                    text = promo.date,
                    style = Bsb.Font.BodyXS.Bold,
                    color = Bsb.Color.Text.Others500,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_12))

                Text(
                    text = promo.description,
                    style = Bsb.Font.BodyS.Medium,
                    color = Bsb.Color.Text.Neutral950,
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))
            }
        }
    }
}

package com.bsb.newmobile.dashboard.presentation.promo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R
import com.bsb.newmobile.dashboard.domain.model.Promo

@Composable
fun PromoScreen(
    promos: List<Promo>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onPromoClick: (Promo) -> Unit = {},
) {
    val colors = Bsb.Color.baseColor

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BsbTopBar(
                title = stringResource(R.string.title_promo),
                variant = BsbTopBarVariant.BRANDED,
                onBackClick = onBackClick,
            )
        },
        containerColor = colors.gray50,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = Dimension.SIZE_24,
                vertical = Dimension.SIZE_16,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        ) {
            items(promos, key = { it.id }) { promo ->
                PromoCard(
                    promo = promo,
                    onClick = { onPromoClick(promo) },
                )
            }
        }
    }
}

@Composable
private fun PromoCard(
    promo: Promo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Bsb.Color.baseColor

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(
                role = Role.Button,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White,
        shadowElevation = Dimension.SIZE_2,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = promo.imageRes ?: R.drawable.sample_news_banner),
                contentDescription = promo.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_112)
                    .clip(
                        RoundedCornerShape(
                            topStart = Dimension.SIZE_16,
                            topEnd = Dimension.SIZE_16,
                        ),
                    ),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
            ) {
                Text(
                    text = promo.date,
                    style = Bsb.Font.caption3,
                    color = colors.gray950,
                )
                Text(
                    text = promo.title,
                    style = Bsb.Font.text5,
                    color = colors.gray950,
                )
            }
        }
    }
}

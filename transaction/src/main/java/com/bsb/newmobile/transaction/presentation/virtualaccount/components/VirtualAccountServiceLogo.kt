package com.bsb.newmobile.transaction.presentation.virtualaccount.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.atom.image.FlexibleImage
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import com.bsb.newmobile.transaction.R

/** The service logo; when it is missing or fails to load, the parent category icon, then the generic placeholder. */
@Composable
internal fun VirtualAccountServiceLogo(
    logoUrl: String,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    categoryIconUrl: String = "",
) {
    var isLogoFailed by remember(logoUrl) { mutableStateOf(false) }
    val isCategoryIconShown = categoryIconUrl.isNotBlank() && (logoUrl.isBlank() || isLogoFailed)

    FlexibleImage(
        // Category icons are round, same as on the category screen
        modifier = if (isCategoryIconShown) modifier.clip(CircleShape) else modifier,
        style = ImageConfig.Url(
            url = if (isCategoryIconShown) categoryIconUrl else logoUrl,
            placeholder = R.drawable.ic_va_category_placeholder,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            size = ImageSize.Fixed(size, size),
        ),
        onError = { if (!isCategoryIconShown) isLogoFailed = true },
    )
}

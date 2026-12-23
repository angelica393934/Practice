package com.bsb.newmobile.coreui.atom.image

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import coil3.request.placeholder
import com.bsb.newmobile.coreui.atom.image.model.ImageConfig
import com.bsb.newmobile.coreui.atom.image.model.ImageSize
import timber.log.Timber

@Composable
fun FlexibleImage(
    modifier: Modifier = Modifier,
    style: ImageConfig,
    onError: (() -> Unit)? = null,
) {
    val sizedModifier = modifier.then(
        when (val s = style.size) {
            is ImageSize.Fixed -> Modifier.size(s.width, s.height)
            is ImageSize.FixedWidth -> Modifier.width(s.width)
            is ImageSize.FixedHeight -> Modifier.height(s.height)
            is ImageSize.Ratio -> {
                var m: Modifier = Modifier.aspectRatio(s.aspectRatio)
                s.maxWidth?.let { m = m.widthIn(max = it) }
                m
            }
            is ImageSize.Custom -> s.modifier
        }
    )

    when (style) {
        is ImageConfig.Resource -> {
            Image(
                painter = painterResource(style.id),
                contentDescription = style.contentDescription,
                modifier = sizedModifier,
                contentScale = style.contentScale,
                alignment = style.alignment
            )
        }

        is ImageConfig.Url -> {
            val context = LocalContext.current
            val imageRequest = remember(style.url, style.placeholder, style.error, style.crossfade) {
                ImageRequest.Builder(context)
                    .data(style.url)
                    .crossfade(style.crossfade)
                    .apply {
                        style.placeholder?.takeIf { it != 0 }?.let { placeholder(it) }
                        style.error?.takeIf { it != 0 }?.let { error(it) }
                    }
                    .listener(
                        onError = { _, result ->
                            Timber.tag("FlexibleImage")
                                .e("Failed to load ${style.url}: ${result.throwable}")
                        }
                    )
                    .build()
            }

            AsyncImage(
                model = imageRequest,
                contentDescription = style.contentDescription,
                onError = onError?.let { callback -> { callback() } },
                modifier = sizedModifier,
                contentScale = style.contentScale,
                alignment = style.alignment
            )
        }
    }
}
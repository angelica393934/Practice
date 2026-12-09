package com.bsb.newmobile.dashboard.domain.model

import androidx.annotation.DrawableRes

data class Promo(
    val id: String,
    val title: String,
    val date: String,
    @DrawableRes val imageRes: Int? = null,
    val imageUrl: String? = null,
    val contentUrl: String = "",
    val description: String = "",
)

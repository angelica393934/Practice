package com.bsb.newmobile.dashboard.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class NewsDetailRequest(
    val newsId: String
)

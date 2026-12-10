package com.bsb.newmobile.dashboard.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetNewsListRequest(
    val limit: Int = 5,
    val skip: Int = 0
)

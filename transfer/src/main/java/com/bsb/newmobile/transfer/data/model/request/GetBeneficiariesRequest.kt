package com.bsb.newmobile.transfer.data.model.request

import kotlinx.serialization.Serializable

@Serializable
data class GetBeneficiariesRequest(
    val q: String? = null
)

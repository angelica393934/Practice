package com.bsb.newmobile.core.utils

import com.bsb.newmobile.core.extensions.emptyString


data class CurrentLocationAddress(
    val subdistrict: String = emptyString(),
    val village: String = emptyString(),
    val province: String = emptyString(),
    val city: String = emptyString(),
)

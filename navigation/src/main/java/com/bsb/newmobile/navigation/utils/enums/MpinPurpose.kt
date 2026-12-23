package com.bsb.newmobile.navigation.utils.enums

import kotlinx.serialization.Serializable

@Serializable
enum class MpinPurpose {
    CREATE_MPIN,
    TRANSFER,
    VIRTUAL_ACCOUNT,
    UNSPECIFIED
}
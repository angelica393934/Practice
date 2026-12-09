package com.bsb.newmobile.shared.data.mapper

import com.bsb.newmobile.shared.data.model.response.PushFcmTokenResponse
import com.bsb.newmobile.shared.domain.model.PushFcmToken

fun PushFcmTokenResponse?.toDomain(): PushFcmToken =
    PushFcmToken(
        registered = this?.registered ?: false,
    )


package com.bsb.newmobile.shared.data.mapper

import com.bsb.newmobile.core.extensions.orFalse
import com.bsb.newmobile.core.extensions.orZero
import com.bsb.newmobile.corenetwork.model.response.AnonymousSessionDataResponse
import com.bsb.newmobile.shared.data.model.response.ProfileResponse
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.model.Profile

fun AnonymousSessionDataResponse?.toDomain(): AnonymousSessionData = AnonymousSessionData(
    accessToken = this?.accessToken.orEmpty(),
    tokenType = this?.tokenType.orEmpty(),
    expiresIn = this?.expiresIn.orZero(),
    expiredAt = this?.expiredAt.orEmpty()
)

fun ProfileResponse?.toDomain(): Profile = Profile(
    name = this?.name.orEmpty(),
    maskedPhone = this?.maskedPhone.orEmpty(),
    photoUrl = this?.photoUrl.orEmpty(),
    biometricEnabled = this?.biometricEnabled.orFalse(),
    loginPinEnabled = this?.loginPinEnabled.orFalse()
)

package com.bsb.newmobile.authorization.data.mapper

import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.CustomerResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.model.Customer
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.core.extensions.orFalse
import com.bsb.newmobile.core.extensions.orZero

fun OtpDataResponse?.toDomain(): OtpData = OtpData(
    otpRef = this?.otpRef.orEmpty(),
    maskedPhone = this?.maskedPhone.orEmpty(),
    expiresIn = this?.expiresIn.orZero(),
    resendIn = this?.resendIn.orZero()
)

fun VerifyOtpDataResponse?.toDomain(): VerifyOtpData = VerifyOtpData(
    activationToken = this?.activationToken.orEmpty(),
    expiresIn = this?.expiresIn.orZero(),
    userId = this?.userId.orEmpty().ifEmpty { "Robet123" }
)

fun CustomerResponse?.toDomain(): Customer = Customer(
    name = this?.name.orEmpty(),
    maskedPhone = this?.maskedPhone.orEmpty()
)

fun MpinDataResponse?.toDomain(): MpinData = MpinData(
    activated = this?.activated.orFalse(),
    accessToken = this?.accessToken.orEmpty(),
    refreshToken = this?.refreshToken.orEmpty(),
    expiresIn = this?.expiresIn.orZero(),
    customer = this?.customer.toDomain(),
    biometricEnabled = this?.biometricEnabled.orFalse(),
    loginPinEnabled = this?.loginPinEnabled.orFalse()
)

fun BiometricDataResponse?.toDomain(): BiometricData = BiometricData(
    biometricEnabled = this?.biometricEnabled.orFalse()
)

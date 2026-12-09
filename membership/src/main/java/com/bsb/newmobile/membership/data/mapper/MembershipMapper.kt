package com.bsb.newmobile.membership.data.mapper

import com.bsb.newmobile.core.extensions.orFalse
import com.bsb.newmobile.core.extensions.orZero
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.CustomerResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.model.Customer
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.model.SetLoginPinData

fun CustomerResponse?.toDomain(): Customer = Customer(
    name = this?.name.orEmpty(),
    maskedPhone = this?.maskedPhone.orEmpty()
)

fun LoginDataResponse?.toDomain(): LoginData = LoginData(
    accessToken = this?.accessToken.orEmpty(),
    refreshToken = this?.refreshToken.orEmpty(),
    expiresIn = this?.expiresIn.orZero(),
    customer = this?.customer.toDomain(),
    biometricEnabled = this?.biometricEnabled.orFalse(),
    loginPinEnabled = this?.loginPinEnabled.orFalse()
)

fun CreateCredentialsDataResponse?.toDomain(): CreateCredentialsData = CreateCredentialsData(
    userId = this?.userId.orEmpty()
)

fun SetLoginPinDataResponse?.toDomain(): SetLoginPinData = SetLoginPinData(
    loginPinEnabled = this?.loginPinEnabled.orFalse()
)

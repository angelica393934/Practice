package com.bsb.newmobile.authorization.domain.repository

import com.bsb.newmobile.authorization.data.model.request.ResetCredentialsRequest
import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.core.base.BaseRepository

interface AuthorizationRepository : BaseRepository {
    suspend fun requestActivationOtp(phoneNumber: String): OtpData
    suspend fun verifyActivationOtp(otpRef: String, otp: String): VerifyOtpData
    suspend fun resendOtp(otpRef: String): OtpData
    suspend fun createMpin(mpin: String): MpinData
    suspend fun enableBiometric(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): BiometricData

    suspend fun disableBiometric(): BiometricData
    suspend fun resetCredentials(request: ResetCredentialsRequest): Result<Unit>
}

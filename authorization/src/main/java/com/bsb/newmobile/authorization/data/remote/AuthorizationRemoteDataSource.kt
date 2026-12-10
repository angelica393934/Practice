package com.bsb.newmobile.authorization.data.remote

import com.bsb.newmobile.authorization.data.model.request.ResetCredentialsRequest
import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.corenetwork.model.ApiResponse

interface AuthorizationRemoteDataSource : RemoteDataSource {
    suspend fun requestActivationOtp(phoneNumber: String): ApiResponse<OtpDataResponse>
    suspend fun verifyActivationOtp(otpRef: String, otp: String): ApiResponse<VerifyOtpDataResponse>
    suspend fun resendOtp(otpRef: String): ApiResponse<OtpDataResponse>
    suspend fun createMpin(mpin: String): ApiResponse<MpinDataResponse>
    suspend fun enableBiometric(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): ApiResponse<BiometricDataResponse>

    suspend fun disableBiometric(): ApiResponse<BiometricDataResponse>
    suspend fun resetCredentials(request: ResetCredentialsRequest): ApiResponse<Unit>
}

package com.bsb.newmobile.authorization.data.remote

import com.bsb.newmobile.authorization.data.model.request.CreateMpinRequest
import com.bsb.newmobile.authorization.data.model.request.DeviceKeyRequest
import com.bsb.newmobile.authorization.data.model.request.EnableBiometricRequest
import com.bsb.newmobile.authorization.data.model.request.RequestActivationOtpRequest
import com.bsb.newmobile.authorization.data.model.request.ResendOtpRequest
import com.bsb.newmobile.authorization.data.model.request.ResetCredentialsRequest
import com.bsb.newmobile.authorization.data.model.request.VerifyActivationOtpRequest
import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class AuthorizationRemoteDataSourceImpl @Inject constructor(
    private val apiClient: AuthorizationApiClient
) : AuthorizationRemoteDataSource {

    override suspend fun requestActivationOtp(phoneNumber: String): ApiResponse<OtpDataResponse> {
        return safeApiCall {
            apiClient.requestActivationOtp(RequestActivationOtpRequest(phoneNumber = phoneNumber))
        }
    }

    override suspend fun verifyActivationOtp(
        otpRef: String,
        otp: String
    ): ApiResponse<VerifyOtpDataResponse> {
        return safeApiCall {
            apiClient.verifyActivationOtp(
                VerifyActivationOtpRequest(otpRef = otpRef, otp = otp)
            )
        }
    }

    override suspend fun resendOtp(otpRef: String): ApiResponse<OtpDataResponse> {
        return safeApiCall {
            apiClient.resendOtp(ResendOtpRequest(otpRef = otpRef))
        }
    }

    override suspend fun createMpin(mpin: String): ApiResponse<MpinDataResponse> {
        return safeApiCall {
            apiClient.createMpin(
                CreateMpinRequest(
                    mpin = mpin,
                    deviceKey = DeviceKeyRequest.Default
                )
            )
        }
    }

    override suspend fun enableBiometric(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): ApiResponse<BiometricDataResponse> {
        // TODO: replace with real device signature once device binding/signing is available
        val signature = UUID.randomUUID().toString().replace("-", "")
        return safeApiCall {
            apiClient.enableBiometric(
                timestamp = Instant.now().toString(),
                nonce = UUID.randomUUID().toString(),
                signature = signature,
                request = EnableBiometricRequest(
                    publicKey = publicKey,
                    keyAlgorithm = keyAlgorithm,
                    biometricType = biometricType,
                )
            )
        }
    }

    override suspend fun disableBiometric(): ApiResponse<BiometricDataResponse> {
        return safeApiCall {
            apiClient.disableBiometric()
        }
    }

    override suspend fun resetCredentials(request: ResetCredentialsRequest): ApiResponse<Unit> {
        return safeApiCall {
            apiClient.resetCredentials(request)
        }
    }
}

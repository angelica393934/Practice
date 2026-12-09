package com.bsb.newmobile.authorization.data.remote

import com.bsb.newmobile.authorization.data.model.request.CreateMpinRequest
import com.bsb.newmobile.authorization.data.model.request.EnableBiometricRequest
import com.bsb.newmobile.authorization.data.model.request.RequestActivationOtpRequest
import com.bsb.newmobile.authorization.data.model.request.ResendOtpRequest
import com.bsb.newmobile.authorization.data.model.request.VerifyActivationOtpRequest
import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import com.bsb.newmobile.corenetwork.interceptor.ActivationAuth
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthorizationApiClient {
    @POST("v1/auth/activation/otp")
    suspend fun requestActivationOtp(
        @Body request: RequestActivationOtpRequest
    ): Response<ApiResponse<OtpDataResponse>>

    @POST("v1/auth/activation/verify")
    suspend fun verifyActivationOtp(
        @Body request: VerifyActivationOtpRequest
    ): Response<ApiResponse<VerifyOtpDataResponse>>

    @POST("v1/auth/otp/resend")
    suspend fun resendOtp(
        @Body request: ResendOtpRequest
    ): Response<ApiResponse<OtpDataResponse>>

    @ActivationAuth
    @POST("v1/auth/activation/mpin")
    suspend fun createMpin(
        @Body request: CreateMpinRequest
    ): Response<ApiResponse<MpinDataResponse>>

    @POST("v1/auth/biometric")
    suspend fun enableBiometric(
        @Header(HeaderKeys.TIMESTAMP) timestamp: String,
        @Header(HeaderKeys.NONCE) nonce: String,
        @Header(HeaderKeys.SIGNATURE) signature: String,
        @Body request: EnableBiometricRequest
    ): Response<ApiResponse<BiometricDataResponse>>

    @DELETE("v1/auth/biometric")
    suspend fun disableBiometric(): Response<ApiResponse<BiometricDataResponse>>
}

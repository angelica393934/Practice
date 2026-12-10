package com.bsb.newmobile.authorization.data.repository

import com.bsb.newmobile.authorization.data.mapper.toDomain
import com.bsb.newmobile.authorization.data.model.request.ResetCredentialsRequest
import com.bsb.newmobile.authorization.data.remote.AuthorizationRemoteDataSource
import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import com.bsb.newmobile.corenetwork.session.SessionStore
import com.bsb.newmobile.core.extensions.suspendRunCatching
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AuthorizationRepositoryImpl @Inject constructor(
    override val remoteDataSource: AuthorizationRemoteDataSource,
    private val sessionStore: SessionStore,
    private val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase
) : AuthorizationRepository {

    override suspend fun requestActivationOtp(phoneNumber: String): OtpData {
        val response = remoteDataSource.requestActivationOtp(phoneNumber)
        return response.data.toDomain()
    }

    override suspend fun verifyActivationOtp(otpRef: String, otp: String): VerifyOtpData {
        val response = remoteDataSource.verifyActivationOtp(otpRef, otp)
        val verifyOtpData = response.data.toDomain()
        // Activation token is sent as Bearer (via SessionInterceptor + @ActivationAuth) for
        // create credentials & create MPIN only; other endpoints keep using AUTH_TOKEN
        if (verifyOtpData.activationToken.isNotEmpty()) {
            sessionStore.saveActivationToken(verifyOtpData.activationToken)
        }
        return verifyOtpData
    }

    override suspend fun resendOtp(otpRef: String): OtpData {
        val response = remoteDataSource.resendOtp(otpRef)
        return response.data.toDomain()
    }

    override suspend fun createMpin(mpin: String): MpinData {
        val response = remoteDataSource.createMpin(mpin)
        val mpinData = response.data.toDomain()
        sessionStore.finishActivation(mpinData.accessToken, mpinData.refreshToken)
        registerPushFcmToken(mpinData.accessToken)
        return mpinData
    }

    private suspend fun registerPushFcmToken(accessToken: String) {
        if (accessToken.isEmpty()) return
        try {
            syncPushFcmTokenUseCase()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "Failed to register push FCM token after activation")
        }
    }

    override suspend fun enableBiometric(
        publicKey: String,
        keyAlgorithm: String,
        biometricType: String
    ): BiometricData {
        val response = remoteDataSource.enableBiometric(publicKey, keyAlgorithm, biometricType)
        return response.data.toDomain()
    }

    override suspend fun disableBiometric(): BiometricData {
        val response = remoteDataSource.disableBiometric()
        return response.data.toDomain()
    }

    override suspend fun resetCredentials(request: ResetCredentialsRequest): Result<Unit> = suspendRunCatching {
        remoteDataSource.resetCredentials(request)
        Unit
    }.onFailure { if (it is CancellationException) throw it }
}

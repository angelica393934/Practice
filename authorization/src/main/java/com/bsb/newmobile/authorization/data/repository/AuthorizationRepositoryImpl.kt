package com.bsb.newmobile.authorization.data.repository

import com.bsb.newmobile.authorization.data.mapper.toDomain
import com.bsb.newmobile.authorization.data.remote.AuthorizationRemoteDataSource
import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.model.OtpData
import com.bsb.newmobile.authorization.domain.model.VerifyOtpData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class AuthorizationRepositoryImpl @Inject constructor(
    override val remoteDataSource: AuthorizationRemoteDataSource,
    private val securedPreferenceDataStore: SecuredPreferenceDataStore,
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
            securedPreferenceDataStore.save(
                TokenKeys.ACTIVATION_TOKEN,
                verifyOtpData.activationToken
            )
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
        securedPreferenceDataStore.remove(TokenKeys.ACTIVATION_TOKEN)
        if (mpinData.accessToken.isNotEmpty()) {
            securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, mpinData.accessToken)
        }
        if (mpinData.refreshToken.isNotEmpty()) {
            securedPreferenceDataStore.save(TokenKeys.REFRESH_TOKEN, mpinData.refreshToken)
        }
        registerPushFcmToken(mpinData.accessToken)
        return mpinData
    }

    private suspend fun registerPushFcmToken(accessToken: String) {
        if (accessToken.isEmpty()) return
        try {
            // getEager reads an in-memory copy that updates after save returns. Without this wait
            // the push token would be registered under the previous anonymous session.
            withTimeoutOrNull(STORE_SYNC_TIMEOUT_MILLIS.milliseconds) {
                securedPreferenceDataStore.observeOrNull(TokenKeys.AUTH_TOKEN)
                    .first { it == accessToken }
            }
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

    private companion object {
        const val STORE_SYNC_TIMEOUT_MILLIS = 1_000L
    }
}

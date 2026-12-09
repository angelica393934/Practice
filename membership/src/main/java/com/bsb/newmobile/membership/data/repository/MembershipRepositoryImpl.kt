package com.bsb.newmobile.membership.data.repository

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.model.isBiometricNotActivated
import com.bsb.newmobile.corenetwork.model.isLoginPinNotActivated
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.membership.data.mapper.toDomain
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.remote.MembershipRemoteDataSource
import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.model.SetLoginPinData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import timber.log.Timber
import javax.inject.Inject

class MembershipRepositoryImpl @Inject constructor(
    override val remoteDataSource: MembershipRemoteDataSource,
    private val securedPreferenceDataStore: SecuredPreferenceDataStore,
    private val biometricStorage: BiometricStorage,
    private val loginPinStorage: LoginPinStorage,
    private val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase? = null,
) : MembershipRepository {

    override suspend fun loginWithPassword(userId: String, password: String): LoginData {
        val response = login(
            LoginRequest(method = "PASSWORD", userId = userId, password = password)
        )
        val loginData = response.data.toDomain()
        saveTokens(loginData.accessToken, loginData.refreshToken)
        clearDisabledLoginSecurity(response.data)
        registerPushFcmToken()
        return loginData
    }

    override suspend fun loginWithPin(pin: String): LoginData {
        val response = login(
            LoginRequest(method = "PIN", pin = pin)
        )
        val loginData = response.data.toDomain()
        saveTokens(loginData.accessToken, loginData.refreshToken)
        clearDisabledLoginSecurity(response.data)
        registerPushFcmToken()
        return loginData
    }

    override suspend fun loginWithBiometric(
        timestamp: String,
        nonce: String,
        signature: String
    ): LoginData {
        val response = login(
            LoginRequest(
                method = "BIOMETRIC",
                timestamp = timestamp,
                nonce = nonce,
                signature = signature
            )
        )
        val loginData = response.data.toDomain()
        saveTokens(loginData.accessToken, loginData.refreshToken)
        clearDisabledLoginSecurity(response.data)
        registerPushFcmToken()
        return loginData
    }

    private suspend fun registerPushFcmToken() {
        try {
            syncPushFcmTokenUseCase?.invoke()
        } catch (e: Exception) {
            Timber.w(e, "Failed to register push FCM token after login")
        }
    }

    override suspend fun createCredentials(
        userId: String,
        password: String
    ): CreateCredentialsData {
        val response = remoteDataSource.createCredentials(userId, password)
        return response.data.toDomain()
    }

    override suspend fun setLoginPin(pin: String): SetLoginPinData {
        val response = remoteDataSource.setLoginPin(pin)
        return response.data.toDomain()
    }

    private suspend fun login(request: LoginRequest): ApiResponse<LoginDataResponse> =
        try {
            remoteDataSource.login(request)
        } catch (e: ApiException) {
            if (e.isBiometricNotActivated) biometricStorage.setBiometricActive(false)
            if (e.isLoginPinNotActivated) loginPinStorage.setLoginPinActive(false)
            throw e
        }

    // Reads the raw response since the mapper turns a missing field into false
    private suspend fun clearDisabledLoginSecurity(response: LoginDataResponse?) {
        if (response?.biometricEnabled == false) biometricStorage.setBiometricActive(false)
        if (response?.loginPinEnabled == false) loginPinStorage.setLoginPinActive(false)
    }

    private suspend fun saveTokens(accessToken: String, refreshToken: String) {
        if (accessToken.isNotEmpty()) {
            securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, accessToken)
        }
        if (refreshToken.isNotEmpty()) {
            securedPreferenceDataStore.save(TokenKeys.REFRESH_TOKEN, refreshToken)
        }
    }
}

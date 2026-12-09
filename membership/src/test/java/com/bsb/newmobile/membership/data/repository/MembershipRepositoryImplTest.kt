package com.bsb.newmobile.membership.data.repository

import com.bsb.newmobile.authorization.storage.BiometricStorage
import com.bsb.newmobile.authorization.storage.LoginPinStorage
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.CustomerResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import com.bsb.newmobile.membership.data.remote.MembershipRemoteDataSource
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class MembershipRepositoryImplTest {

    private val remoteDataSource: MembershipRemoteDataSource = mockk()
    private val securedPreferenceDataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private val biometricStorage: BiometricStorage = mockk(relaxed = true)
    private val loginPinStorage: LoginPinStorage = mockk(relaxed = true)
    private lateinit var repository: MembershipRepositoryImpl

    @Before
    fun setUp() {
        repository = MembershipRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            biometricStorage,
            loginPinStorage
        )
    }

    private fun stubLogin(biometricEnabled: Boolean?, loginPinEnabled: Boolean?) {
        coEvery { remoteDataSource.login(any()) } returns ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = LoginDataResponse(
                accessToken = "access_123",
                refreshToken = "refresh_456",
                biometricEnabled = biometricEnabled,
                loginPinEnabled = loginPinEnabled
            )
        )
    }

    @Test
    fun `given response disables both when loginWithPassword called then clears both storages`() =
        runTest {
            stubLogin(biometricEnabled = false, loginPinEnabled = false)

            repository.loginWithPassword("robet01", "SecretPassword!")

            coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
            coVerify(exactly = 1) { loginPinStorage.setLoginPinActive(false) }
        }

    @Test
    fun `given response disables both when loginWithPin called then clears both storages`() =
        runTest {
            stubLogin(biometricEnabled = false, loginPinEnabled = false)

            repository.loginWithPin("246813")

            coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
            coVerify(exactly = 1) { loginPinStorage.setLoginPinActive(false) }
        }

    @Test
    fun `given response disables both when loginWithBiometric called then clears both storages`() =
        runTest {
            stubLogin(biometricEnabled = false, loginPinEnabled = false)

            repository.loginWithBiometric("time", "nonce", "sig")

            coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
            coVerify(exactly = 1) { loginPinStorage.setLoginPinActive(false) }
        }

    @Test
    fun `given response keeps both enabled when login called then storages stay untouched`() =
        runTest {
            stubLogin(biometricEnabled = true, loginPinEnabled = true)

            repository.loginWithPassword("robet01", "SecretPassword!")

            coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
            coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
        }

    @Test
    fun `given E_AUTH_9 when login fails then clears only login pin and rethrows`() = runTest {
        coEvery { remoteDataSource.login(any()) } throws ApiException(
            httpStatusCode = 400,
            code = "E_AUTH_9"
        )

        assertThrows(ApiException::class.java) {
            runBlocking { repository.loginWithPin("246813") }
        }

        coVerify(exactly = 1) { loginPinStorage.setLoginPinActive(false) }
        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
    }

    @Test
    fun `given E_AUTH_10 when login fails then clears only biometric and rethrows`() = runTest {
        coEvery { remoteDataSource.login(any()) } throws ApiException(
            httpStatusCode = 400,
            code = "E_AUTH_10"
        )

        assertThrows(ApiException::class.java) {
            runBlocking { repository.loginWithBiometric("time", "nonce", "sig") }
        }

        coVerify(exactly = 1) { biometricStorage.setBiometricActive(false) }
        coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
    }

    @Test
    fun `given other api error when login fails then storages stay untouched`() = runTest {
        coEvery { remoteDataSource.login(any()) } throws ApiException(
            httpStatusCode = 400,
            code = "E_AUTH_11"
        )

        assertThrows(ApiException::class.java) {
            runBlocking { repository.loginWithPin("246813") }
        }

        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
        coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
    }

    @Test
    fun `given response omits flags when login called then storages stay untouched`() = runTest {
        stubLogin(biometricEnabled = null, loginPinEnabled = null)

        repository.loginWithPassword("robet01", "SecretPassword!")

        coVerify(exactly = 0) { biometricStorage.setBiometricActive(any()) }
        coVerify(exactly = 0) { loginPinStorage.setLoginPinActive(any()) }
    }

    @Test
    fun `when loginWithPassword called then delegates to remoteDataSource and maps to domain`() =
        runTest {
            val loginReq =
                LoginRequest(method = "PASSWORD", userId = "robet01", password = "SecretPassword!")
            val apiResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = LoginDataResponse(
                    accessToken = "access_123",
                    refreshToken = "refresh_456",
                    expiresIn = 900,
                    customer = CustomerResponse("Robet", "0813 **** 5566")
                )
            )
            coEvery { remoteDataSource.login(loginReq) } returns apiResponse

            val result = repository.loginWithPassword("robet01", "SecretPassword!")
            assertEquals("access_123", result.accessToken)
            assertEquals("Robet", result.customer.name)
            coVerify(exactly = 1) { remoteDataSource.login(loginReq) }
        }

    @Test
    fun `when setLoginPin called then delegates to remoteDataSource and maps to domain`() =
        runTest {
            val apiResponse = ApiResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = SetLoginPinDataResponse(loginPinEnabled = true)
            )
            coEvery { remoteDataSource.setLoginPin("246813") } returns apiResponse

            val result = repository.setLoginPin("246813")
            assertEquals(true, result.loginPinEnabled)
            coVerify(exactly = 1) { remoteDataSource.setLoginPin("246813") }
        }

    @Test
    fun `when createCredentials called then delegates and returns domain model`() = runTest {
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = CreateCredentialsDataResponse(userId = "robet01")
        )
        coEvery { remoteDataSource.createCredentials("robet01", "Rahasia123!") } returns apiResponse

        val result = repository.createCredentials("robet01", "Rahasia123!")
        assertEquals("robet01", result.userId)
        coVerify(exactly = 1) { remoteDataSource.createCredentials("robet01", "Rahasia123!") }
    }

    @Test
    fun `given successful loginWithPassword then syncPushFcmTokenUseCase is called`() = runTest {
        // Given
        val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk()
        val repoWithPush = MembershipRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            biometricStorage,
            loginPinStorage,
            syncPushFcmTokenUseCase
        )
        stubLogin(biometricEnabled = true, loginPinEnabled = true)
        coEvery { syncPushFcmTokenUseCase() } returns Result.success(PushFcmToken(registered = true))

        // When
        val result = repoWithPush.loginWithPassword("robet01", "SecretPassword!")

        // Then
        assertEquals("access_123", result.accessToken)
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `given successful loginWithPin then syncPushFcmTokenUseCase is called`() = runTest {
        // Given
        val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk()
        val repoWithPush = MembershipRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            biometricStorage,
            loginPinStorage,
            syncPushFcmTokenUseCase
        )
        stubLogin(biometricEnabled = true, loginPinEnabled = true)
        coEvery { syncPushFcmTokenUseCase() } returns Result.success(PushFcmToken(registered = true))

        // When
        val result = repoWithPush.loginWithPin("246813")

        // Then
        assertEquals("access_123", result.accessToken)
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `given successful loginWithBiometric then syncPushFcmTokenUseCase is called`() = runTest {
        // Given
        val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk()
        val repoWithPush = MembershipRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            biometricStorage,
            loginPinStorage,
            syncPushFcmTokenUseCase
        )
        stubLogin(biometricEnabled = true, loginPinEnabled = true)
        coEvery { syncPushFcmTokenUseCase() } returns Result.success(PushFcmToken(registered = true))

        // When
        val result = repoWithPush.loginWithBiometric("time", "nonce", "sig")

        // Then
        assertEquals("access_123", result.accessToken)
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `given syncPushFcmTokenUseCase fails when login called then login still succeeds`() = runTest {
        // Given
        val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk()
        val repoWithPush = MembershipRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            biometricStorage,
            loginPinStorage,
            syncPushFcmTokenUseCase
        )
        stubLogin(biometricEnabled = true, loginPinEnabled = true)
        coEvery { syncPushFcmTokenUseCase() } throws RuntimeException("Network error")

        // When
        val result = repoWithPush.loginWithPassword("robet01", "SecretPassword!")

        // Then
        assertEquals("access_123", result.accessToken)
        coVerify(exactly = 1) { syncPushFcmTokenUseCase() }
    }
}

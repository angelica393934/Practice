package com.bsb.newmobile.authorization.data.repository

import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.CustomerResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import com.bsb.newmobile.authorization.data.remote.AuthorizationRemoteDataSource
import com.bsb.newmobile.core.datastore.SecuredPreferenceDataStore
import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.TokenKeys
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.usecase.SyncPushFcmTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AuthorizationRepositoryImplTest {

    private val remoteDataSource: AuthorizationRemoteDataSource = mockk()
    private val securedPreferenceDataStore: SecuredPreferenceDataStore = mockk(relaxed = true)
    private val syncPushFcmTokenUseCase: SyncPushFcmTokenUseCase = mockk()
    private lateinit var repository: AuthorizationRepositoryImpl

    @Before
    fun setUp() {
        repository = AuthorizationRepositoryImpl(
            remoteDataSource,
            securedPreferenceDataStore,
            syncPushFcmTokenUseCase
        )
        every { securedPreferenceDataStore.observeOrNull(TokenKeys.AUTH_TOKEN) } returns flowOf("acc")
        coEvery { syncPushFcmTokenUseCase() } returns Result.success(PushFcmToken(registered = true))
    }

    private fun mpinResponse(accessToken: String? = "acc") = ApiResponse(
        success = true,
        code = "OK",
        message = "Success",
        data = MpinDataResponse(
            activated = true,
            accessToken = accessToken,
            refreshToken = "ref",
            expiresIn = 900,
            customer = CustomerResponse("Robet", "0813 **** 5566")
        )
    )

    @Test
    fun `when createMpin called then delegates and returns domain model`() = runTest {
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = MpinDataResponse(
                activated = true,
                accessToken = "acc",
                refreshToken = "ref",
                expiresIn = 900,
                customer = CustomerResponse("Robet", "0813 **** 5566")
            )
        )
        coEvery { remoteDataSource.createMpin("135790") } returns apiResponse

        val result = repository.createMpin("135790")
        assertEquals(true, result.activated)
        assertEquals("acc", result.accessToken)
        assertEquals("Robet", result.customer.name)
        coVerify(exactly = 1) { remoteDataSource.createMpin("135790") }
    }

    @Test
    fun `when createMpin succeeds then push token is synced after session is saved`() = runTest {
        coEvery { remoteDataSource.createMpin("135790") } returns mpinResponse()

        repository.createMpin("135790")

        coVerifyOrder {
            securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, "acc")
            syncPushFcmTokenUseCase()
        }
    }

    @Test
    fun `when createMpin returns no access token then push token is not synced`() = runTest {
        coEvery { remoteDataSource.createMpin("135790") } returns mpinResponse(accessToken = null)

        repository.createMpin("135790")

        coVerify(exactly = 0) { syncPushFcmTokenUseCase() }
    }

    @Test
    fun `when push token sync fails then createMpin still succeeds`() = runTest {
        coEvery { remoteDataSource.createMpin("135790") } returns mpinResponse()
        coEvery { syncPushFcmTokenUseCase() } throws IllegalStateException("sync failed")

        val result = repository.createMpin("135790")

        assertEquals(true, result.activated)
    }

    @Test
    fun `when enableBiometric called then delegates and returns domain model`() = runTest {
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = BiometricDataResponse(biometricEnabled = true)
        )
        coEvery {
            remoteDataSource.enableBiometric(
                "pubKey",
                "ES256",
                "FACE"
            )
        } returns apiResponse

        val result = repository.enableBiometric("pubKey", "ES256", "FACE")
        assertEquals(true, result.biometricEnabled)
        coVerify(exactly = 1) { remoteDataSource.enableBiometric("pubKey", "ES256", "FACE") }
    }

    @Test
    fun `when disableBiometric called then delegates and returns domain model`() = runTest {
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = BiometricDataResponse(biometricEnabled = false)
        )
        coEvery { remoteDataSource.disableBiometric() } returns apiResponse

        val result = repository.disableBiometric()
        assertEquals(false, result.biometricEnabled)
        coVerify(exactly = 1) { remoteDataSource.disableBiometric() }
    }

    @Test
    fun `when verifyActivationOtp called then saves activation token separately from auth token`() =
        runTest {
        val apiResponse = ApiResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = VerifyOtpDataResponse(activationToken = "act_token_123", expiresIn = 600)
        )
        coEvery { remoteDataSource.verifyActivationOtp("ref_1", "123456") } returns apiResponse

        val result = repository.verifyActivationOtp("ref_1", "123456")
        assertEquals("act_token_123", result.activationToken)
        coVerify(exactly = 1) {
            securedPreferenceDataStore.save(TokenKeys.ACTIVATION_TOKEN, "act_token_123")
        }
            coVerify(exactly = 0) {
                securedPreferenceDataStore.save(TokenKeys.AUTH_TOKEN, any())
        }
    }
}

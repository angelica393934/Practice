package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.core.notification.FcmTokenProvider
import com.bsb.newmobile.core.notification.NotificationPermissionChecker
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SyncPushFcmTokenUseCaseTest {

    private val updatePushFcmTokenUseCase: UpdatePushFcmTokenUseCase = mockk()
    private val fcmTokenProvider: FcmTokenProvider = mockk()
    private val notificationPermissionChecker: NotificationPermissionChecker = mockk()
    private lateinit var syncUseCase: SyncPushFcmTokenUseCase

    @Before
    fun setUp() {
        syncUseCase = SyncPushFcmTokenUseCaseImpl(
            updatePushFcmTokenUseCase = updatePushFcmTokenUseCase,
            fcmTokenProvider = fcmTokenProvider,
            notificationPermissionChecker = notificationPermissionChecker,
        )
    }

    @Test
    fun `given valid fcm token and permission granted when invoke called then delegates to updatePushFcmTokenUseCase`() =
        runTest {
            // Given
            val token = "sample_fcm_token_123"
            val expectedResult = PushFcmToken(registered = true)
            coEvery { fcmTokenProvider.getPushToken() } returns token
            every { notificationPermissionChecker.isPermissionGranted() } returns true
            coEvery {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = true,
                )
            } returns Result.success(expectedResult)

            // When
            val result = syncUseCase()

            // Then
            assertTrue(result.isSuccess)
            assertEquals(true, result.getOrNull()?.registered)
            coVerify(exactly = 1) {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = true,
                )
            }
        }

    @Test
    fun `given valid fcm token and permission not granted when invoke called then delegates with permissionGranted false`() =
        runTest {
            // Given
            val token = "sample_fcm_token_123"
            val expectedResult = PushFcmToken(registered = true)
            coEvery { fcmTokenProvider.getPushToken() } returns token
            every { notificationPermissionChecker.isPermissionGranted() } returns false
            coEvery {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = false,
                )
            } returns Result.success(expectedResult)

            // When
            val result = syncUseCase()

            // Then
            assertTrue(result.isSuccess)
            assertEquals(true, result.getOrNull()?.registered)
            coVerify(exactly = 1) {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = false,
                )
            }
        }

    @Test
    fun `given null fcm token when invoke called then returns registered false without calling updatePushFcmTokenUseCase`() =
        runTest {
            // Given
            coEvery { fcmTokenProvider.getPushToken() } returns null

            // When
            val result = syncUseCase()

            // Then
            assertTrue(result.isSuccess)
            assertEquals(false, result.getOrNull()?.registered)
            coVerify(exactly = 0) {
                updatePushFcmTokenUseCase(any(), any(), any())
            }
        }

    @Test
    fun `given empty fcm token when invoke called then returns registered false without calling updatePushFcmTokenUseCase`() =
        runTest {
            // Given
            coEvery { fcmTokenProvider.getPushToken() } returns ""

            // When
            val result = syncUseCase()

            // Then
            assertTrue(result.isSuccess)
            assertEquals(false, result.getOrNull()?.registered)
            coVerify(exactly = 0) {
                updatePushFcmTokenUseCase(any(), any(), any())
            }
        }

    @Test
    fun `given updatePushFcmTokenUseCase fails when invoke called then returns failure Result`() =
        runTest {
            // Given
            val token = "sample_fcm_token_123"
            val exception = RuntimeException("Server error")
            coEvery { fcmTokenProvider.getPushToken() } returns token
            every { notificationPermissionChecker.isPermissionGranted() } returns true
            coEvery {
                updatePushFcmTokenUseCase(
                    pushToken = token,
                    platform = "ANDROID",
                    permissionGranted = true,
                )
            } returns Result.failure(exception)

            // When
            val result = syncUseCase()

            // Then
            assertFalse(result.isSuccess)
            assertTrue(result.isFailure)
            assertEquals(exception, result.exceptionOrNull())
        }
}


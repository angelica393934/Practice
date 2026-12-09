package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.data.model.request.PushFcmTokenRequest
import com.bsb.newmobile.shared.domain.model.PushFcmToken
import com.bsb.newmobile.shared.domain.repository.DeviceRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdatePushFcmTokenUseCaseTest {

    private val repository: DeviceRepository = mockk()
    private lateinit var useCase: UpdatePushFcmTokenUseCase

    @Before
    fun setUp() {
        useCase = UpdatePushFcmTokenUseCaseImpl(repository)
    }

    @Test
    fun `given repository returns success when invoke with request called then returns success Result`() =
        runTest {
            // Given
            val request = PushFcmTokenRequest(
                pushToken = "sample_token",
                platform = "ANDROID",
                permissionGranted = true,
            )
            val expectedToken = PushFcmToken(registered = true)
            coEvery { repository.updatePushToken(request) } returns Result.success(expectedToken)

            // When
            val result = useCase(request)

            // Then
            assertTrue(result.isSuccess)
            assertEquals(expectedToken, result.getOrNull())
            coVerify(exactly = 1) { repository.updatePushToken(request) }
        }

    @Test
    fun `given repository returns success when invoke with parameters called then returns success Result`() =
        runTest {
            // Given
            val expectedToken = PushFcmToken(registered = true)
            coEvery {
                repository.updatePushToken("sample_token", "ANDROID", true)
            } returns Result.success(expectedToken)

            // When
            val result = useCase(
                pushToken = "sample_token",
                platform = "ANDROID",
                permissionGranted = true,
            )

            // Then
            assertTrue(result.isSuccess)
            assertEquals(expectedToken, result.getOrNull())
            coVerify(exactly = 1) { repository.updatePushToken("sample_token", "ANDROID", true) }
        }

    @Test
    fun `given repository returns failure when invoke called then returns failure Result`() =
        runTest {
            // Given
            val request = PushFcmTokenRequest(
                pushToken = "sample_token",
                platform = "ANDROID",
                permissionGranted = true,
            )
            val exception = RuntimeException("Network error")
            coEvery { repository.updatePushToken(request) } returns Result.failure(exception)

            // When
            val result = useCase(request)

            // Then
            assertTrue(result.isFailure)
            assertEquals(exception, result.exceptionOrNull())
            coVerify(exactly = 1) { repository.updatePushToken(request) }
        }
}


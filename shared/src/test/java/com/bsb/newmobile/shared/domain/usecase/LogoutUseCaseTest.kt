package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.shared.domain.model.AnonymousSessionData
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class LogoutUseCaseTest {

    private val repository: SharedRepository = mockk()
    private val generateAnonymousTokenUseCase: GenerateAnonymousTokenUseCase = mockk()
    private lateinit var logoutUseCase: LogoutUseCaseImpl

    @Before
    fun setUp() {
        logoutUseCase = LogoutUseCaseImpl(repository, generateAnonymousTokenUseCase)
    }

    @Test
    fun `when LogoutUseCase invoked then delegates to repository and regenerates anonymous token`() = runTest {
        // Given
        coEvery { repository.logout() } returns Unit
        coEvery { generateAnonymousTokenUseCase(waitForConnection = false) } returns
            AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")

        // When
        logoutUseCase()

        // Then
        coVerify(exactly = 1) { repository.logout() }
        coVerify(exactly = 1) { generateAnonymousTokenUseCase(waitForConnection = false) }
    }

    @Test
    fun `given repository logout fails when LogoutUseCase invoked then still regenerates anonymous token`() =
        runTest {
            // Given
            coEvery { repository.logout() } throws ApiException(httpStatusCode = 500, message = "Server error")
            coEvery { generateAnonymousTokenUseCase(waitForConnection = false) } returns
                AnonymousSessionData("jwt_acc", "Bearer", 900, "1755639300")

            // When
            try {
                logoutUseCase()
                fail("Expected ApiException")
            } catch (e: ApiException) {
                // Then
                coVerify(exactly = 1) { generateAnonymousTokenUseCase(waitForConnection = false) }
            }
        }
}

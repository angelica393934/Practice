package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.repository.SharedRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SetPrimaryAccountUseCaseTest {

    private val repository: SharedRepository = mockk()
    private lateinit var useCase: SetPrimaryAccountUseCase

    @Before
    fun setUp() {
        useCase = SetPrimaryAccountUseCaseImpl(repository)
    }

    @Test
    fun `when invoke called with accountNumber then delegates to repository and returns its result`() =
        runTest {
            val targetAccountNumber = "1988877165"
            val expected =
                SetPrimaryAccountResult(accountNumber = targetAccountNumber, isPrimary = true)
            coEvery { repository.setPrimaryAccount(targetAccountNumber) } returns Result.success(
                expected
            )

            val result = useCase(targetAccountNumber)

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
            coVerify(exactly = 1) { repository.setPrimaryAccount(targetAccountNumber) }
        }

    @Test
    fun `when repository fails then returns failure`() = runTest {
        val error = IllegalStateException("boom")
        coEvery { repository.setPrimaryAccount(any()) } returns Result.failure(error)

        val result = useCase("1988877165")

        assertTrue(result.isFailure)
        assertSame(error, result.exceptionOrNull())
    }
}

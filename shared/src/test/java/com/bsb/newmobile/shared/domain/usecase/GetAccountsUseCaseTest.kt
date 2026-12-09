package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetAccountsUseCaseTest {

    private val repository: AccountRepository = mockk()
    private lateinit var useCase: GetAccountsUseCase

    private val mockAccounts = listOf(
        UserAccount(
            accountNumber = "1988877771",
            ownerName = "ROBET DAVIS CHANIAGO",
            accountType = "SAVINGS",
            productName = "Tabungan",
            currency = "IDR",
            balance = 1000000.0,
            formattedBalance = "Rp1,000,000.00",
            isPrimary = true,
        ),
        UserAccount(
            accountNumber = "1988877165",
            ownerName = "ROBET DAVIS CHANIAGO",
            accountType = "SAVINGS",
            productName = "Giro",
            currency = "IDR",
            balance = 21221112.0,
            formattedBalance = "Rp21,221,112.00",
            isPrimary = false,
        ),
    )

    @Before
    fun setUp() {
        coEvery { repository.getAccounts() } returns Result.success(mockAccounts)
        useCase = GetAccountsUseCaseImpl(repository)
    }

    @Test
    fun `when invoke called then returns accounts from repository`() = runTest {
        val result = useCase()
        assertTrue(result.isSuccess)

        val accounts = result.getOrNull()
        assertTrue(!accounts.isNullOrEmpty())
        assertEquals(2, accounts?.size)

        val primaryAccount = accounts?.firstOrNull { it.isPrimary }
        assertEquals("1988877771", primaryAccount?.accountNumber)
    }
}

package com.bsb.newmobile.shared.data.repository

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountListResponse
import com.bsb.newmobile.shared.data.remote.AccountRemoteDataSource
import com.bsb.newmobile.shared.domain.repository.AccountRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AccountRepositoryImplTest {

    private val remoteDataSource: AccountRemoteDataSource = mockk()
    private lateinit var repository: AccountRepository

    @Before
    fun setUp() {
        repository = AccountRepositoryImpl(remoteDataSource)
    }

    @Test
    fun `when getAccounts succeeds then returns domain accounts`() = runTest {
        val mockResponse = BaseResponse(
            data = UserAccountListResponse(
                items = listOf(
                    UserAccountItemResponse(
                        accountNumber = "1988877771",
                        ownerName = "ROBET DAVIS CHANIAGO",
                        accountType = "SAVINGS",
                        productName = "Simpeda",
                        currency = "IDR",
                        balance = "1245000.00",
                        isPrimary = true,
                    )
                )
            )
        )
        coEvery { remoteDataSource.getAccounts() } returns mockResponse

        val result = repository.getAccounts()

        assertTrue(result.isSuccess)
        val accounts = result.getOrNull()
        assertEquals(1, accounts?.size)
        assertEquals("1988877771", accounts?.first()?.accountNumber)
        assertTrue(accounts?.first()?.isPrimary == true)
    }

    @Test
    fun `when setPrimaryAccount succeeds then returns domain result`() = runTest {
        val mockResponse = BaseResponse(
            data = SetPrimaryAccountResponse(
                accountNumber = "1988877165",
                isPrimary = true,
            )
        )
        coEvery { remoteDataSource.setPrimaryAccount("1988877165") } returns mockResponse

        val result = repository.setPrimaryAccount("1988877165")

        assertTrue(result.isSuccess)
        val data = result.getOrNull()
        assertEquals("1988877165", data?.accountNumber)
        assertTrue(data?.isPrimary == true)
    }

    @Test
    fun `isBalanceVisible defaults to false and setBalanceVisible updates state`() = runTest {
        org.junit.Assert.assertFalse(repository.isBalanceVisible.value)

        repository.setBalanceVisible(true)
        assertTrue(repository.isBalanceVisible.value)

        repository.setBalanceVisible(false)
        org.junit.Assert.assertFalse(repository.isBalanceVisible.value)
    }
}

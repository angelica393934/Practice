package com.bsb.newmobile.accountsummary.domain.usecase

import com.bsb.newmobile.accountsummary.MainCoroutineRule
import com.bsb.newmobile.accountsummary.domain.TransactionHistoryRepository
import com.bsb.newmobile.shared.domain.usecase.GetTransactionHistoryUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetTransactionHistoryUseCaseTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val repository: TransactionHistoryRepository = mockk()
    private lateinit var useCase: GetTransactionHistoryUseCase

    @Before
    fun setUp() {
        every { repository.getTransactions(any(), any(), any(), any(), any(), any(), any(), any()) } returns flowOf()
        every { repository.getAccountTransactions(any(), any(), any(), any(), any(), any()) } returns flowOf()
        useCase = GetTransactionHistoryUseCaseImpl(repository)
    }

    @Test
    fun `when invoke called with default parameters then calls getTransactions on repository`() = runTest {
        // When
        val flow = useCase()

        // Then
        assertNotNull(flow)
        verify { repository.getTransactions(null, null, null, null, null, null, null) }
    }

    @Test
    fun `when invoke called with accountNumber then calls getAccountTransactions on repository`() = runTest {
        // When
        val flow = useCase(
            accountNumber = "1988877771",
            startDate = "2025-08-01",
            endDate = "2025-08-06",
            direction = "DEBIT",
        )

        // Then
        assertNotNull(flow)
        verify {
            repository.getAccountTransactions(
                accountNumber = "1988877771",
                startDate = "2025-08-01",
                endDate = "2025-08-06",
                type = "DEBIT",
                query = null,
            )
        }
    }

    @Test
    fun `when invoke called with date range filter then returns flow of paging data`() = runTest {
        // When
        val flow = useCase(
            startDate = "2025-08-01",
            endDate = "2025-08-06",
        )

        // Then
        assertNotNull(flow)
        verify { repository.getTransactions("2025-08-01", "2025-08-06", null, null, null, null, null) }
    }

    @Test
    fun `when invoke called with category filter then returns flow of paging data`() = runTest {
        // When
        val flow = useCase(
            category = "TRANSFER",
        )

        // Then
        assertNotNull(flow)
        verify { repository.getTransactions(null, null, "TRANSFER", null, null, null, null) }
    }

    @Test
    fun `when invoke called with direction and status filter then returns flow of paging data`() = runTest {
        // When
        val flow = useCase(
            direction = "DEBIT",
            status = "SUCCESS",
        )

        // Then
        assertNotNull(flow)
        verify { repository.getTransactions(null, null, null, "DEBIT", "SUCCESS", null, null) }
    }

    @Test
    fun `when invoke called with search query then returns flow of paging data`() = runTest {
        // When
        val flow = useCase(
            query = "DAHLAN",
        )

        // Then
        assertNotNull(flow)
        verify { repository.getTransactions(null, null, null, null, null, null, "DAHLAN") }
    }
}

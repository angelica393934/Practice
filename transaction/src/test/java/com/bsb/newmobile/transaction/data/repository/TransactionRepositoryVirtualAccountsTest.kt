package com.bsb.newmobile.transaction.data.repository

import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountsRequest
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionRepositoryVirtualAccountsTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val remoteDataSource: TransactionRemoteDataSource = mockk()
    private val repository = TransactionRepositoryImpl(remoteDataSource)

    @Test
    fun `given no items when list is loaded then shows the suggestions`() = runTest {
        givenPage(skip = 0, items = emptyList(), suggestions = listOf("90289"))

        assertEquals(listOf("90289"), loadAllServiceCodes())
    }

    @Test
    fun `given a suggestion repeats an item when list is loaded then it is shown once`() = runTest {
        givenPage(skip = 0, items = listOf("A", "B"), suggestions = listOf("B", "C"))

        assertEquals(listOf("A", "B", "C"), loadAllServiceCodes())
    }

    @Test
    fun `given a short page filled up by suggestions when list is loaded then no next page is requested`() =
        runTest {
            givenPage(skip = 0, items = codes(1..8), suggestions = listOf("S1", "S2", "S3"))

            assertEquals(codes(1..8) + listOf("S1", "S2", "S3"), loadAllServiceCodes())
            coVerify(exactly = 1) { remoteDataSource.getVirtualAccounts(any()) }
        }

    @Test
    fun `given suggestions repeat across pages when list is loaded then every service is shown once`() =
        runTest {
            givenPage(skip = 0, items = codes(1..10), suggestions = listOf("12", "S1"))
            givenPage(skip = 10, items = codes(11..13), suggestions = listOf("1", "S1"))

            assertEquals(codes(1..10) + listOf("12", "S1", "11", "13"), loadAllServiceCodes())
            coVerify(exactly = 2) { remoteDataSource.getVirtualAccounts(any()) }
        }

    private fun codes(range: IntRange) = range.map { it.toString() }

    private fun givenPage(skip: Int, items: List<String>, suggestions: List<String>) {
        coEvery {
            remoteDataSource.getVirtualAccounts(
                GetVirtualAccountsRequest(
                    categoryId = "",
                    skip = skip,
                    limit = 10,
                    keyword = "key"
                ),
            )
        } returns BaseResponse(
            success = true,
            code = "OK",
            message = "Success",
            data = VirtualAccountListResponse(
                items = items.map(::service),
                suggestions = suggestions.map(::service),
            ),
        )
    }

    private fun service(code: String) =
        VirtualAccountResponse(serviceCode = code, name = "Service $code")

    /** Loads the first page, then scrolls to the end once to trigger the next one if there is any. */
    private suspend fun TestScope.loadAllServiceCodes(): List<String> {
        val presenter = object : PagingDataPresenter<VirtualAccountService>(
            mainContext = coroutineRule.testDispatcher,
        ) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<VirtualAccountService>) =
                Unit
        }
        val collectJob = backgroundScope.launch(coroutineRule.testDispatcher) {
            repository.getVirtualAccounts(categoryId = null, keyword = "key")
                .collectLatest { presenter.collectFrom(it) }
        }
        coroutineRule.testDispatcher.scheduler.advanceUntilIdle()
        presenter[presenter.size - 1]
        coroutineRule.testDispatcher.scheduler.advanceUntilIdle()
        val codes = presenter.snapshot().items.map { it.serviceCode }
        collectJob.cancel()
        return codes
    }
}

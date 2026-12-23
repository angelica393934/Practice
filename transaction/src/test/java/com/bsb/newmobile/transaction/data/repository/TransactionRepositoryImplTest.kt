package com.bsb.newmobile.transaction.data.repository

import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountListResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionRepositoryImplTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val remoteDataSource: TransactionRemoteDataSource = mockk()
    private lateinit var repository: TransactionRepositoryImpl

    @Before
    fun setUp() {
        coEvery { remoteDataSource.getVirtualAccountCategories() } returns BaseResponse(
            data = VirtualAccountCategoriesResponse(
                listOf(category("CAT_PDAM", PDAM_ICON), category("CAT_PAJAK", PAJAK_ICON))
            )
        )
        coEvery { remoteDataSource.getVirtualAccounts(any()) } returns BaseResponse(
            data = VirtualAccountListResponse(
                items = listOf(
                    VirtualAccountResponse(serviceCode = "A", name = "A", categoryId = "CAT_PAJAK"),
                    VirtualAccountResponse(serviceCode = "B", name = "B", categoryId = "CAT_PDAM"),
                    VirtualAccountResponse(serviceCode = "C", name = "C", categoryId = "CAT_OTHER"),
                )
            )
        )
        repository = TransactionRepositoryImpl(remoteDataSource)
    }

    @Test
    fun `when categories were loaded then each service gets its category icon without another categories call`() =
        runTest {
            repository.getVirtualAccountCategories()

            val services = items(repository.getVirtualAccounts(categoryId = null, keyword = "a"))

            assertEquals(listOf(PAJAK_ICON, PDAM_ICON, ""), services.map { it.categoryIconUrl })
            coVerify(exactly = 1) { remoteDataSource.getVirtualAccountCategories() }
        }

    @Test
    fun `when categories were not loaded then services have no category icon`() = runTest {
        val services = items(repository.getVirtualAccounts(categoryId = null, keyword = "a"))

        assertEquals(listOf("", "", ""), services.map { it.categoryIconUrl })
        coVerify(exactly = 0) { remoteDataSource.getVirtualAccountCategories() }
    }

    private fun <T : Any> TestScope.items(flow: Flow<PagingData<T>>): List<T> {
        val presenter = object : PagingDataPresenter<T>(Dispatchers.Main) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<T>) = Unit
        }
        backgroundScope.launch(Dispatchers.Main) { flow.collectLatest(presenter::collectFrom) }
        advanceUntilIdle()
        return presenter.snapshot().items
    }

    private fun category(id: String, iconUrl: String) =
        VirtualAccountCategoryResponse(
            categoryId = id,
            name = id,
            iconUrl = iconUrl,
            isActive = true
        )

    private companion object {
        const val PDAM_ICON = "https://cdn.example.com/pdam.png"
        const val PAJAK_ICON = "https://cdn.example.com/pajak.png"
    }
}

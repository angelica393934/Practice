package com.bsb.newmobile.transaction.data.repository

import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transaction.MainCoroutineRule
import com.bsb.newmobile.transaction.data.model.request.DeleteVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.EditVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountSavedListRequest
import com.bsb.newmobile.transaction.data.model.response.DeleteVirtualAccountSavedResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFormatResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedListResponse
import com.bsb.newmobile.transaction.data.remote.TransactionRemoteDataSource
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionRepositorySavedListTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val remoteDataSource: TransactionRemoteDataSource = mockk()
    private val repository = TransactionRepositoryImpl(remoteDataSource)

    @Test
    fun `when getVirtualAccountSavedList is collected then calls remoteDataSource with zero-based skip and maps items`() =
        runTest {
            coEvery { remoteDataSource.getVirtualAccountSavedList(any()) } returns BaseResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = VirtualAccountSavedListResponse(
                    items = listOf(
                        savedItemResponse("SAV-883920", "Pajak Rumah Belitung"),
                        savedItemResponse("SAV-883921", "UKT UNSRI Siti"),
                    ),
                    totalSaved = 2,
                    maxSavedLimit = 20,
                ),
            )

            val items = collectPagingItems(repository.getVirtualAccountSavedList(keyword = ""))

            coVerify(exactly = 1) {
                remoteDataSource.getVirtualAccountSavedList(
                    GetVirtualAccountSavedListRequest(skip = 0, limit = 10, keyword = ""),
                )
            }
            assertEquals(listOf("SAV-883920", "SAV-883921"), items.map { it.savedRecipientId })
            assertEquals(listOf("Pajak Rumah Belitung", "UKT UNSRI Siti"), items.map { it.alias })
        }

    @Test
    fun `when getVirtualAccountSavedList is searched with keyword then passes keyword to remoteDataSource`() =
        runTest {
            coEvery { remoteDataSource.getVirtualAccountSavedList(any()) } returns BaseResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = VirtualAccountSavedListResponse(
                    items = listOf(savedItemResponse("SAV-883920", "Pajak Rumah Belitung")),
                    totalSaved = 1,
                    maxSavedLimit = 20,
                ),
            )

            val items = collectPagingItems(repository.getVirtualAccountSavedList(keyword = "Pajak"))

            coVerify(exactly = 1) {
                remoteDataSource.getVirtualAccountSavedList(
                    GetVirtualAccountSavedListRequest(skip = 0, limit = 10, keyword = "Pajak"),
                )
            }
            assertEquals(1, items.size)
            assertEquals("SAV-883920", items.first().savedRecipientId)
        }

    @Test
    fun `when editVirtualAccountSaved is called then trims alias and calls remoteDataSource`() =
        runTest {
            coEvery { remoteDataSource.editVirtualAccountSaved(any()) } returns BaseResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = savedItemResponse("SAV-883920", "Pajak Rumah Belitung").copy(vaFormat = null),
            )

            val updated = repository.editVirtualAccountSaved(
                savedRecipientId = "SAV-883920",
                alias = "  Pajak Rumah Belitung  ",
            )

            coVerify(exactly = 1) {
                remoteDataSource.editVirtualAccountSaved(
                    EditVirtualAccountSavedRequest(
                        savedRecipientId = "SAV-883920",
                        alias = "Pajak Rumah Belitung",
                    ),
                )
            }
            assertEquals("SAV-883920", updated.savedRecipientId)
            assertEquals("Pajak Rumah Belitung", updated.alias)
        }

    @Test
    fun `when deleteVirtualAccountSaved is called then calls remoteDataSource with savedRecipientId`() =
        runTest {
            coEvery { remoteDataSource.deleteVirtualAccountSaved(any()) } returns BaseResponse(
                success = true,
                code = "OK",
                message = "Success",
                data = DeleteVirtualAccountSavedResponse(),
            )

            repository.deleteVirtualAccountSaved(savedRecipientId = "SAV-883920")

            coVerify(exactly = 1) {
                remoteDataSource.deleteVirtualAccountSaved(
                    DeleteVirtualAccountSavedRequest(savedRecipientId = "SAV-883920"),
                )
            }
        }

    private suspend fun TestScope.collectPagingItems(
        flow: Flow<PagingData<VirtualAccountSavedItem>>,
    ): List<VirtualAccountSavedItem> {
        val refreshed = CompletableDeferred<Unit>()
        val presenter = object : PagingDataPresenter<VirtualAccountSavedItem>(
            mainContext = coroutineRule.testDispatcher,
        ) {
            override suspend fun presentPagingDataEvent(
                event: PagingDataEvent<VirtualAccountSavedItem>,
            ) {
                if (event is PagingDataEvent.Refresh) {
                    refreshed.complete(Unit)
                }
            }
        }
        val collectJob = backgroundScope.launch {
            flow.collectLatest { pagingData -> presenter.collectFrom(pagingData) }
        }
        refreshed.await()
        val items = presenter.snapshot().items
        collectJob.cancel()
        return items
    }

    private fun savedItemResponse(
        id: String,
        alias: String,
    ) = VirtualAccountSavedItemResponse(
        savedRecipientId = id,
        alias = alias,
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        categoryId = "CAT_PAJAK_DAERAH",
        categoryName = "Pajak Daerah",
        fullVaNumber = "905328000123456",
        prefixCode = "90532",
        subscriberNumber = "8000123456",
        customerName = "BUDI SANTOSO",
        billerReference = "BILL-BLT-202612-8821",
        vaFormat = VirtualAccountFormatResponse(
            prefixCode = "90532",
            fullNumberLengths = listOf(15),
            subscriberNumberMinLength = 10,
            subscriberNumberMaxLength = 10,
            stripPrefixOnceOnly = true,
            inputHint = "Masukkan 10 digit nomor pelanggan",
        ),
    )
}

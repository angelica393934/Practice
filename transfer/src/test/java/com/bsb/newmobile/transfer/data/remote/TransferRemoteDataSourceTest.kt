package com.bsb.newmobile.transfer.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientItemResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientsDataResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class TransferRemoteDataSourceTest {

    private val apiClient: TransferApiClient = mockk()
    private lateinit var remoteDataSource: TransferRemoteDataSource

    @Before
    fun setUp() {
        remoteDataSource = TransferRemoteDataSourceImpl(apiClient)
    }

    @Test
    fun `given success response when getRecentRecipients then returns BaseResponse body`() = runTest {
        // Given
        val itemDto = RecentRecipientItemResponse(
            name = "Muhammad Yahya",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877999",
        )
        val expected = BaseResponse(
            data = RecentRecipientsDataResponse(items = listOf(itemDto)),
            success = true,
            code = "OK",
            message = "Success"
        )
        coEvery { apiClient.getRecentRecipients() } returns Response.success(expected)

        // When
        val result = remoteDataSource.getRecentRecipients()

        // Then
        assertTrue(result.success == true)
        assertEquals("OK", result.code)
        assertEquals(1, result.result?.items?.size)
        assertEquals("Muhammad Yahya", result.result?.items?.first()?.name)
    }
}


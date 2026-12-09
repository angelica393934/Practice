package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetRecentRecipientsUseCaseTest {

    private val repository: TransferRepository = mockk()
    private lateinit var useCase: GetRecentRecipientsUseCase

    private val mockRecipients = listOf(
        TransferRecipient(
            name = "Muhammad Yahya",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877771",
            lastTransferAt = "2025-08-20T04:20:00+07:00",
            nameInitials = "RT",
        ),
        TransferRecipient(
            name = "Mustofa Ibrahim",
            bankCode = "MANDIRI",
            bankName = "Bank Mandiri",
            accountNumber = "176619726561521",
            lastTransferAt = "2025-08-19T10:15:00+07:00",
            nameInitials = "RT",
        ),
        TransferRecipient(
            name = "Roger Taylor",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "01234567890",
            lastTransferAt = "2025-08-18T14:30:00+07:00",
            nameInitials = "RT",
        ),
    )

    @Before
    fun setUp() {
        coEvery { repository.getRecentRecipients() } returns mockRecipients
        useCase = GetRecentRecipientsUseCaseImpl(repository)
    }

    @Test
    fun `when invoke then returns mock recipient list with expected data`() = runTest {
        // When
        val result = useCase()

        // Then
        assertTrue(result.isNotEmpty())
        assertEquals(3, result.size)
        assertEquals("Muhammad Yahya", result[0].name)
        assertEquals("Bank Sumselbabel", result[0].bankName)
        assertEquals("1988877771", result[0].accountNumber)
        assertEquals("RT", result[0].nameInitials)

        assertEquals("Mustofa Ibrahim", result[1].name)
        assertEquals("Bank Mandiri", result[1].bankName)

        assertEquals("Roger Taylor", result[2].name)
        assertEquals("Bank Sumselbabel", result[2].bankName)
    }
}

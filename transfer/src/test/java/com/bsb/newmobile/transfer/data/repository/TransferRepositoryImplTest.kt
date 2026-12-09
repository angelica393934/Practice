package com.bsb.newmobile.transfer.data.repository

import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity
import com.bsb.newmobile.transfer.data.local.TransferLocalDataSource
import com.bsb.newmobile.transfer.data.remote.TransferRemoteDataSource
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import kotlin.time.Instant

class TransferRepositoryImplTest {

    private val remoteDataSource: TransferRemoteDataSource = mockk()
    private val localDataSource: TransferLocalDataSource = mockk(relaxed = true)
    private lateinit var repository: TransferRepository

    @Before
    fun setUp() {
        repository = TransferRepositoryImpl(remoteDataSource, localDataSource)
    }

    @Test
    fun `given local data source returns recipients when getRecentRecipients then returns mapped domain list`() =
        runTest {
        // Given
            val entity = RecentRecipientEntity(
            bankCode = "BSB",
            accountNumber = "1988877999",
                name = "Muhammad Yahya",
                bankName = "Bank Sumselbabel",
                alias = "Yahya",
                lastTransferAt = Instant.parse("2025-08-20T04:20:00Z"),
        )
            coEvery { localDataSource.getRecentRecipients(any()) } returns listOf(entity)

        // When
        val result = repository.getRecentRecipients()

        // Then
        assertEquals(1, result.size)
        assertEquals("Muhammad Yahya", result.first().name)
        assertEquals("BSB", result.first().bankCode)
        assertEquals("Bank Sumselbabel", result.first().bankName)
        assertEquals("1988877999", result.first().accountNumber)
            assertEquals("Yahya", result.first().alias)
            assertEquals("MY", result.first().nameInitials)
            assertEquals("2025-08-20T04:20:00Z", result.first().lastTransferAt)
            coVerify(exactly = 0) { remoteDataSource.getRecentRecipients() }
        }

    @Test
    fun `when saveRecentRecipient then saves mapped entity to local data source`() = runTest {
        // Given
        val recipient = TempRecipient(
            inquiryId = "inq_1",
            name = "Muhammad Yahya",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877999",
            aliasName = null,
        )
        val entitySlot = slot<RecentRecipientEntity>()

        // When
        repository.saveRecentRecipient(recipient)

        // Then
        coVerify { localDataSource.saveRecentRecipient(capture(entitySlot), any()) }
        assertEquals("BSB", entitySlot.captured.bankCode)
        assertEquals("1988877999", entitySlot.captured.accountNumber)
        assertEquals("Muhammad Yahya", entitySlot.captured.name)
        assertEquals("Bank Sumselbabel", entitySlot.captured.bankName)
        assertEquals("", entitySlot.captured.alias)
    }
}

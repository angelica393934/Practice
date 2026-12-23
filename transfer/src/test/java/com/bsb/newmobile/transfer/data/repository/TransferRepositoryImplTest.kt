package com.bsb.newmobile.transfer.data.repository

import com.bsb.newmobile.core.database.entitiy.RecentRecipientEntity
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transfer.data.local.TransferLocalDataSource
import com.bsb.newmobile.transfer.data.model.request.TransferServicesRequest
import com.bsb.newmobile.transfer.data.model.response.TransferDailyLimitResponse
import com.bsb.newmobile.transfer.data.model.response.TransferServiceItemResponse
import com.bsb.newmobile.transfer.data.model.response.TransferServicesDataResponse
import com.bsb.newmobile.transfer.data.remote.TransferRemoteDataSource
import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    // TODO(transfer-otp-api): replace these with remote data source tests once the API is ready
    @Test
    fun `when requestTransferOtp then returns mocked otp session for the quote`() = runTest {
        val result = repository.requestTransferOtp("qt_01")

        assertEquals("mock-transfer-otp-qt_01", result.otpRef)
        assertEquals(180, result.expiresIn)
    }

    @Test
    fun `given mocked valid otp when verifyTransferOtp then succeeds`() = runTest {
        repository.verifyTransferOtp("qt_01", "otp_ref", "123456")
    }

    @Test
    fun `given other otp when verifyTransferOtp then throws invalid otp`() = runTest {
        val error = runCatching { repository.verifyTransferOtp("qt_01", "otp_ref", "000000") }
            .exceptionOrNull() as ApiException

        assertEquals("E_OTP_1", error.code)
    }

    @Test
    fun `when getTransferServices then parses amounts and drops items without a service code`() = runTest {
        val request = slot<TransferServicesRequest>()
        coEvery { remoteDataSource.getTransferServices(capture(request)) } returns BaseResponse(
            success = true,
            code = "OK",
            data = TransferServicesDataResponse(
                items = listOf(
                    TransferServiceItemResponse(
                        serviceCode = "INHOUSE",
                        fee = "0.00",
                        minAmount = "10000.00",
                        maxAmount = "50000000.00",
                        dailyLimit = TransferDailyLimitResponse(
                            maxAmount = "100000000.00",
                            usedAmount = "25000000.00",
                            remainingAmount = "75000000.00",
                            maxCount = 20,
                            remainingCount = 17,
                        ),
                        availableMaxAmount = "50000000.00",
                    ),
                    TransferServiceItemResponse(serviceCode = null, fee = "6500.00"),
                ),
            ),
        )

        val result = repository.getTransferServices(transferType = "BSB", bankCode = "BSB").getOrThrow()

        assertEquals(TransferServicesRequest("BSB", "BSB"), request.captured)
        assertEquals(1, result.size)
        val service = result.first()
        assertEquals("INHOUSE", service.serviceCode)
        assertEquals(0L, service.fee)
        assertEquals(10_000L, service.minAmount)
        assertEquals(50_000_000L, service.maxAmount)
        assertEquals(50_000_000L, service.availableMaxAmount)
        assertEquals(75_000_000L, service.dailyLimit?.remainingAmount)
        assertEquals(17, service.dailyLimit?.remainingCount)
    }

    @Test
    fun `given empty data when getTransferServices then returns empty list`() = runTest {
        coEvery { remoteDataSource.getTransferServices(any()) } returns BaseResponse(success = true, data = null)

        val result = repository.getTransferServices(transferType = "BSB", bankCode = "120").getOrThrow()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `given interbank when getTransferServices then returns services from the api`() = runTest {
        val request = TransferServicesRequest(transferType = "014", bankCode = "014")
        coEvery { remoteDataSource.getTransferServices(request) } returns BaseResponse(
            success = true,
            code = "OK",
            data = TransferServicesDataResponse(
                items = listOf(
                    TransferServiceItemResponse(serviceCode = "ONLINE", fee = "6500.00"),
                    TransferServiceItemResponse(serviceCode = "BI_FAST", fee = "2500.00"),
                ),
            ),
        )

        val result = repository.getTransferServices(transferType = "014", bankCode = "014").getOrThrow()

        assertEquals(listOf("ONLINE", "BI_FAST"), result.map { it.serviceCode })
        assertEquals(listOf(6_500L, 2_500L), result.map { it.fee })
        coVerify(exactly = 1) { remoteDataSource.getTransferServices(request) }
    }
}

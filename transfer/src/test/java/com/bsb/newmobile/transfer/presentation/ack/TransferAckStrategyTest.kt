package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TransferAckStrategyTest {

    private val getTransferReceiptUseCase: GetTransferReceiptUseCase = mockk()
    private val saveRecentRecipientUseCase: SaveRecentRecipientUseCase = mockk(relaxed = true)
    private val strategy = TransferAckStrategy(getTransferReceiptUseCase, saveRecentRecipientUseCase)

    private val mockReceipt = TransferReceipt(
        reference = "BSB20250820004202",
        status = "SUCCESS",
        statusLabel = "Berhasil",
        transactedAt = "2025-08-20T04:20:00+07:00",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        source = TransferAccountParty(accountNumber = "1988877771", ownerName = "ROBET"),
        destination = TransferAccountParty(name = "MUHAMMAD YAHYA", bankName = "Bank Sumselbabel", accountNumber = "1988877999"),
        amount = 500000L,
        fee = 0L,
        total = 500000L,
    )

    @Before
    fun setUp() {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt
    }

    @Test
    fun `when load then returns the mapped receipt`() = runTest {
        val receipt = strategy.load("BSB20250820004202")

        assertEquals("BSB20250820004202", receipt.id)
        assertEquals(AckStatus.SUCCESS, receipt.status)
    }

    @Test
    fun `given success receipt when load then saves recent recipient`() = runTest {
        strategy.load("BSB20250820004202")

        coVerify(exactly = 1) { saveRecentRecipientUseCase(mockReceipt) }
    }

    @Test
    fun `given pending receipt when load then does not save recent recipient`() = runTest {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt.copy(status = "PENDING")

        strategy.load("BSB20250820004202")

        coVerify(exactly = 0) { saveRecentRecipientUseCase(any()) }
    }

    @Test
    fun `given failed receipt when load then does not save recent recipient`() = runTest {
        coEvery { getTransferReceiptUseCase(any()) } returns mockReceipt.copy(status = "FAILED")

        strategy.load("BSB20250820004202")

        coVerify(exactly = 0) { saveRecentRecipientUseCase(any()) }
    }

    @Test
    fun `given saving recent recipient fails when load then receipt is still returned`() = runTest {
        coEvery { saveRecentRecipientUseCase(any()) } throws IllegalStateException("db error")

        val receipt = strategy.load("BSB20250820004202")

        assertEquals("BSB20250820004202", receipt.reference)
    }
}

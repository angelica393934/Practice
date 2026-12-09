package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SaveRecentRecipientUseCaseTest {

    private val repository: TransferRepository = mockk(relaxed = true)
    private lateinit var useCase: SaveRecentRecipientUseCase

    private val receipt = TransferReceipt(
        reference = "BSB20250820004202",
        status = "SUCCESS",
        statusLabel = "Berhasil",
        transactedAt = "2025-08-20T04:20:00+07:00",
        transferType = "BSB",
        serviceLabel = "Transfer Sesama",
        source = TransferAccountParty(accountNumber = "1988877771"),
        destination = TransferAccountParty(name = "MUHAMMAD YAHYA", accountNumber = "1988877999"),
        amount = 500000L,
        fee = 0L,
        total = 500000L,
    )

    private val tempRecipient = TempRecipient(
        inquiryId = "inq_1",
        name = "Muhammad Yahya",
        bankCode = "BSB",
        bankName = "Bank Sumselbabel",
        accountNumber = "1988877999",
    )

    @Before
    fun setUp() {
        useCase = SaveRecentRecipientUseCaseImpl(repository)
    }

    @Test
    fun `given temp recipient when invoke then saves it as recent recipient`() = runTest {
        coEvery { repository.getTempRecipient() } returns tempRecipient

        useCase(receipt)

        coVerify(exactly = 1) { repository.saveRecentRecipient(tempRecipient) }
    }

    @Test
    fun `given no temp recipient when invoke then does not save`() = runTest {
        coEvery { repository.getTempRecipient() } returns null

        useCase(receipt)

        coVerify(exactly = 0) { repository.saveRecentRecipient(any()) }
    }

    @Test
    fun `given own account transfer when invoke then does not save`() = runTest {
        coEvery { repository.getTempRecipient() } returns tempRecipient

        useCase(receipt.copy(transferType = "OWN_ACCOUNT"))

        coVerify(exactly = 0) { repository.saveRecentRecipient(any()) }
    }
}

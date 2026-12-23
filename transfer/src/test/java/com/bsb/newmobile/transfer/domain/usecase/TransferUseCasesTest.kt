package com.bsb.newmobile.transfer.domain.usecase

import com.bsb.newmobile.transfer.domain.model.TempRecipient
import com.bsb.newmobile.transfer.domain.repository.TransferRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferUseCasesTest {

    private val repository: TransferRepository = mockk(relaxed = true)

    @Test
    fun `when GetBanksUseCase invoked then returns list containing BSB`() = runTest {
        val mockBanks = listOf(
            com.bsb.newmobile.transfer.domain.model.Bank(
                bankCode = "BSB",
                bankName = "Bank Sumselbabel",
            )
        )
        coEvery { repository.getBanks() } returns mockBanks

        val useCase = GetBanksUseCaseImpl(repository)
        val result = useCase()

        assertTrue(result.isNotEmpty())
        assertTrue(result.any { it.bankCode == "BSB" && it.bankName == "Bank Sumselbabel" })
    }

    @Test
    fun `when InquireRecipientUseCase invoked then returns recipient inquiry matching mock`() = runTest {
        val mockInquiry = com.bsb.newmobile.transfer.domain.model.RecipientInquiry(
            inquiryId = "inq_01JB76WWGSXCA6JANCTXV3XHYY",
            name = "Muhammad Yahya",
            initials = "MY",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877999",
            expiresIn = 300,
        )
        coEvery { repository.inquireRecipient("BSB", "1988877999") } returns mockInquiry

        val useCase = InquireRecipientUseCaseImpl(repository)
        val result = useCase("BSB", "1988877999")

        assertEquals("inq_01JB76WWGSXCA6JANCTXV3XHYY", result.inquiryId)
        assertEquals("Muhammad Yahya", result.name)
        assertEquals("MY", result.initials)
        assertEquals("BSB", result.bankCode)
        assertEquals("Bank Sumselbabel", result.bankName)
        assertEquals("1988877999", result.accountNumber)
    }

    @Test
    fun `when GetTransferQuoteUseCase invoked then returns quote matching sample`() = runTest {
        val mockQuote = com.bsb.newmobile.transfer.domain.model.TransferQuote(
            quoteId = "qt_01JB7FTC84H3MSVE0E6GG16QDJ",
            transferType = "BSB",
            serviceLabel = "Transfer Sesama",
            executionLabel = "Segera",
            source = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                accountNumber = "1988877771",
                productName = "Simpeda",
                ownerName = "ROBET DAVIS CHANIAGO"
            ),
            destination = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                name = "MUHAMMAD YAHYA",
                bankName = "Bank Sumselbabel",
                accountNumber = "1988877999"
            ),
            amount = 500000L,
            fee = 0L,
            total = 500000L,
            note = "Tabungan bulanan",
            expiresIn = 300
        )
        coEvery {
            repository.quoteTransfer(
                transferType = "BSB",
                sourceAccountNumber = "1988877771",
                inquiryId = "inq_01JB76WWGSXCA6JANCTXV3XHYY",
                destinationAccountNumber = null,
                amount = "500000",
                note = "Tabungan bulanan"
            )
        } returns mockQuote

        val useCase = GetTransferQuoteUseCaseImpl(repository)
        val result = useCase(
            transferType = "BSB",
            sourceAccountNumber = "1988877771",
            inquiryId = "inq_01JB76WWGSXCA6JANCTXV3XHYY",
            amount = "500000",
            note = "Tabungan bulanan"
        )

        assertEquals("qt_01JB7FTC84H3MSVE0E6GG16QDJ", result.quoteId)
        assertEquals("BSB", result.transferType)
        assertEquals(500000L, result.amount)
        assertEquals(0L, result.fee)
        assertEquals(500000L, result.total)
        assertEquals("Tabungan bulanan", result.note)
    }

    @Test
    fun `when ExecuteTransferUseCase invoked then returns receipt matching sample`() = runTest {
        val mockReceipt = com.bsb.newmobile.transfer.domain.model.TransferReceipt(
            reference = "BSB20250820003150",
            status = "SUCCESS",
            statusLabel = "Berhasil",
            transactedAt = "1755638400",
            transferType = "OWN_ACCOUNT",
            serviceLabel = "Rekening Sendiri",
            source = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                accountNumber = "1988877771",
                ownerName = "ROBET DAVIS CHANIAGO",
            ),
            destination = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                name = "ROBET DAVIS CHANIAGO",
                bankName = "Bank Sumselbabel",
                accountNumber = "1988877165",
            ),
            amount = 500000L,
            fee = 0L,
            total = 500000L,
            note = "Tabungan bulanan",
        )
        coEvery { repository.executeTransfer("qt_01JB7FTC84H3MSVE0E6GG16QDJ", "135790", "qt_01JB7FTC84H3MSVE0E6GG16QDJ") } returns mockReceipt

        val useCase = ExecuteTransferUseCaseImpl(repository)
        val result = useCase(
            quoteId = "qt_01JB7FTC84H3MSVE0E6GG16QDJ",
            mpin = "135790"
        )

        assertEquals("BSB20250820003150", result.reference)
        assertEquals("SUCCESS", result.status)
        assertEquals("Berhasil", result.statusLabel)
        assertEquals(500000L, result.total)
    }

    @Test
    fun `when GetTransferReceiptUseCase invoked then returns receipt matching reference`() = runTest {
        val mockReceipt = com.bsb.newmobile.transfer.domain.model.TransferReceipt(
            reference = "BSB20250820004202",
            status = "SUCCESS",
            statusLabel = "Berhasil",
            transactedAt = "1755638400",
            transferType = "BSB",
            serviceLabel = "Transfer Sesama",
            source = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                accountNumber = "1988877771",
                ownerName = "ROBET DAVIS CHANIAGO",
            ),
            destination = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                name = "MUHAMMAD YAHYA",
                bankName = "Bank Sumselbabel",
                accountNumber = "1988877999",
            ),
            amount = 500000L,
            fee = 0L,
            total = 500000L,
            note = "Tabungan bulanan",
        )
        coEvery { repository.getTransferStatus("BSB20250820004202") } returns mockReceipt

        val useCase = GetTransferReceiptUseCaseImpl(repository)
        val result = useCase("BSB20250820004202")

        assertEquals("BSB20250820004202", result.reference)
        assertEquals("SUCCESS", result.status)
        assertEquals("Berhasil", result.statusLabel)
        assertEquals("", result.failureReason)
    }

    @Test
    fun `when GetTransferReceiptUseCase invoked with failed status then returns failure reason`() =
        runTest {
            val mockReceipt = com.bsb.newmobile.transfer.domain.model.TransferReceipt(
                reference = "BSB20250820004203",
                status = "FAILED",
                statusLabel = "Gagal",
                transactedAt = "1755638400",
                transferType = "BSB",
                serviceLabel = "Transfer Sesama",
                source = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                    accountNumber = "1988877771",
                    ownerName = "ROBET DAVIS CHANIAGO",
                ),
                destination = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(
                    name = "MUHAMMAD YAHYA",
                    bankName = "Bank Sumselbabel",
                    accountNumber = "1988877999",
                ),
                amount = 500000L,
                fee = 0L,
                total = 500000L,
            )
            coEvery { repository.getTransferStatus("BSB20250820004203") } returns mockReceipt

            val useCase = GetTransferReceiptUseCaseImpl(repository)
            val result = useCase("BSB20250820004203")

            assertEquals(
                "Transaksi tidak dapat diproses demi keamanan rekening Anda. Hubungi Call Center untuk informasi lebih lanjut.",
                result.failureReason,
            )
    }

    @Test
    fun `when SaveTempRecipientUseCase and GetTempRecipientUseCase invoked then interacts with repository`() = runTest {
        val saveUseCase = SaveTempRecipientUseCaseImpl(repository)
        val getUseCase = GetTempRecipientUseCaseImpl(repository)

        val tempRecipient = TempRecipient(
            inquiryId = "inq_01",
            name = "MUHAMMAD YAHYA",
            bankCode = "BSB",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877999",
            aliasName = "Yahya",
        )

        coEvery { repository.getTempRecipient() } returns tempRecipient

        saveUseCase(tempRecipient)
        coVerify { repository.saveTempRecipient(tempRecipient) }

        val loaded = getUseCase()
        assertNotNull(loaded)
        assertEquals("Yahya", loaded?.aliasName)
    }

    @Test
    fun `when GetSavedRecipientsUseCase invoked then calls repository getSavedRecipients`() = runTest {
        val mockSavedList = listOf(
            com.bsb.newmobile.transfer.domain.model.TransferRecipient(
                name = "Test Beneficiary",
                bankCode = "BSB",
                bankName = "Bank Sumselbabel",
                accountNumber = "12345678",
                id = "bnf_test",
                alias = "Test Alias"
            )
        )
        coEvery { repository.getSavedRecipients(any()) } returns mockSavedList

        val useCase = GetSavedRecipientsUseCaseImpl(repository)
        val result = useCase()

        assertEquals(mockSavedList, result)
        coVerify(exactly = 1) { repository.getSavedRecipients(any()) }
    }

    @Test
    fun `when UpdateSavedRecipientAliasUseCase invoked then calls repository updateSavedRecipientAlias`() = runTest {
        coEvery { repository.updateSavedRecipientAlias("bnf_1", "Yahya Kantor") } returns true

        val useCase = UpdateSavedRecipientAliasUseCaseImpl(repository)
        val result = useCase("bnf_1", "Yahya Kantor")

        assertTrue(result)
        coVerify(exactly = 1) { repository.updateSavedRecipientAlias("bnf_1", "Yahya Kantor") }
    }

    @Test
    fun `when IsTransferOtpRequiredUseCase invoked then returns isOtpRequired from quote`() = runTest {
        val useCase = IsTransferOtpRequiredUseCaseImpl()
        val quoteWithOtp = com.bsb.newmobile.transfer.domain.model.TransferQuote(
            quoteId = "1", transferType = "BSB", serviceLabel = "", executionLabel = "",
            source = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(),
            destination = com.bsb.newmobile.transfer.domain.model.TransferAccountParty(),
            amount = 100, fee = 0, total = 100, isOtpRequired = true
        )
        val quoteWithoutOtp = quoteWithOtp.copy(isOtpRequired = false)

        assertTrue(useCase(quoteWithOtp))
        org.junit.Assert.assertFalse(useCase(quoteWithoutOtp))
    }
}


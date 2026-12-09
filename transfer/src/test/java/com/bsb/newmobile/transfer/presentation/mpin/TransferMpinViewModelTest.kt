package com.bsb.newmobile.transfer.presentation.mpin

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.model.TransferAccountParty
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategyProvider
import com.bsb.newmobile.transfer.MainCoroutineRule
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.ExecuteTransferUseCase
import com.bsb.newmobile.transfer.presentation.mpin.strategy.TransferMpinStrategy
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransferMpinViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val executeTransferUseCase: ExecuteTransferUseCase = mockk()
    private lateinit var strategy: TransferMpinStrategy
    private lateinit var provider: MpinStrategyProvider

    private val mockReceipt = TransferReceipt(
        reference = "BSB20250820003150",
        status = "SUCCESS",
        statusLabel = "Berhasil",
        transactedAt = "1755638400",
        transferType = "OWN_ACCOUNT",
        serviceLabel = "Rekening Sendiri",
        source = TransferAccountParty(
            accountNumber = "1988877771",
            ownerName = "ROBET DAVIS CHANIAGO"
        ),
        destination = TransferAccountParty(
            name = "ROBET DAVIS CHANIAGO",
            bankName = "Bank Sumselbabel",
            accountNumber = "1988877165"
        ),
        amount = 500000L,
        fee = 0L,
        total = 500000L,
        note = "Tabungan bulanan"
    )

    @Before
    fun setUp() {
        strategy = TransferMpinStrategy(executeTransferUseCase)
        provider = MpinStrategyProvider(setOf(strategy))
    }

    @Test
    fun `strategy configuration is correct for transfer`() {
        assertEquals(setOf(MpinPurpose.TRANSFER), strategy.purposes)
        assertFalse(strategy.isTwoStep)
        assertTrue(strategy.showTopBackgroundHeader)
    }

    @Test
    fun `when onNextAction executed then calls executeTransferUseCase`() = runTest {
        coEvery { executeTransferUseCase(any(), any(), any()) } returns mockReceipt

        val param = MpinParam(quoteId = "qt_01JB7R7VWVPSZFA7N5B07W3N0H", alias = "Yahya Alias")
        val result = strategy.onNextAction("135790", param).first()

        assertEquals(mockReceipt, result)
        coVerify {
            executeTransferUseCase(
                "qt_01JB7R7VWVPSZFA7N5B07W3N0H",
                "135790",
                "Yahya Alias"
            )
        }
    }

    @Test
    fun `when onSuccess called then emits NavigateToAck effect`() = runTest {
        val param = MpinParam(quoteId = "qt_01JB7R7VWVPSZFA7N5B07W3N0H")
        var emittedEffect: MpinNavEffect? = null

        strategy.onSuccess(mockReceipt, param) { effect ->
            emittedEffect = effect
        }

        assertEquals(MpinNavEffect.NavigateToAck("BSB20250820003150"), emittedEffect)
    }

    @Test
    fun `when onFailed called then returns CustomError with message`() = runTest {
        val param = MpinParam(quoteId = "qt_01JB7R7VWVPSZFA7N5B07W3N0H")
        val result = strategy.onFailed(RuntimeException("Fitur belum tersedia"), param) { }

        assertTrue(result is MpinFailureResult.CustomError)
        val customError = result as MpinFailureResult.CustomError
        assertTrue(customError.isError)
        assertEquals("Fitur belum tersedia", customError.errorMessage)
        assertEquals(1500L, customError.autoClearErrorMs)
    }

    @Test
    fun `when onBackPressed called then emits NavigateBack effect`() = runTest {
        var emittedEffect: MpinNavEffect? = null
        val result = strategy.onBackPressed(MpinStep.SINGLE) { effect ->
            emittedEffect = effect
        }

        assertEquals(MpinBackResult.NavigateBack, result)
        assertEquals(MpinNavEffect.NavigateBack, emittedEffect)
    }

    @Test
    fun `provider resolves transfer strategy correctly`() {
        val resolved = provider.getStrategy(MpinPurpose.TRANSFER)
        assertEquals(strategy, resolved)
    }
}

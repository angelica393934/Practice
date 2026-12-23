package com.bsb.newmobile.transaction.presentation.virtualaccount.mpin

import com.bsb.newmobile.coreui.R as coreUiR
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinBackResult
import com.bsb.newmobile.shared.domain.strategy.MpinFailureResult
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinParam
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategyProvider
import com.bsb.newmobile.transaction.domain.model.VirtualAccountConfirmReceipt
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedRecipient
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail
import com.bsb.newmobile.transaction.domain.usecase.ConfirmVirtualAccountUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VirtualAccountMpinStrategyTest {

    private val confirmVirtualAccountUseCase: ConfirmVirtualAccountUseCase = mockk()
    private lateinit var strategy: VirtualAccountMpinStrategy
    private lateinit var provider: MpinStrategyProvider

    @Before
    fun setUp() {
        strategy = VirtualAccountMpinStrategy(confirmVirtualAccountUseCase)
        provider = MpinStrategyProvider(setOf(strategy))
    }

    @Test
    fun `strategy configuration matches virtual account mpin design`() {
        assertEquals(setOf(MpinPurpose.VIRTUAL_ACCOUNT), strategy.purposes)
        assertFalse(strategy.isTwoStep)
        assertTrue(strategy.showTopBackgroundHeader)
        assertEquals(coreUiR.string.title_enter_mpin, strategy.getTopBarTitle(MpinStep.SINGLE))
        assertEquals(coreUiR.string.title_tip_privacy, strategy.getBannerTitle(MpinStep.SINGLE))
        assertEquals(coreUiR.string.message_tip_privacy, strategy.getBannerMessage(MpinStep.SINGLE))
        assertEquals(strategy, provider.getStrategy(MpinPurpose.VIRTUAL_ACCOUNT))
    }

    @Test
    fun `when onNextAction executed then confirms the payment with mpin and params`() = runTest {
        val receipt = receipt()
        val param = MpinParam(
            quoteId = "qt_va_01",
            alias = "Pajak Rumah Belitung",
            inquiryId = "INQ-20261208-00981234",
        )
        coEvery {
            confirmVirtualAccountUseCase(
                inquiryId = "INQ-20261208-00981234",
                quoteId = "qt_va_01",
                mpin = "123456",
                saveRecipientAlias = "Pajak Rumah Belitung",
            )
        } returns receipt

        val result = strategy.onNextAction("123456", param).first()

        assertEquals(receipt, result)
        coVerify {
            confirmVirtualAccountUseCase(
                inquiryId = "INQ-20261208-00981234",
                quoteId = "qt_va_01",
                mpin = "123456",
                saveRecipientAlias = "Pajak Rumah Belitung",
            )
        }
    }

    @Test
    fun `when onSuccess called with receipt then emits NavigateToVirtualAccountAck`() = runTest {
        var emittedEffect: MpinNavEffect? = null

        strategy.onSuccess(receipt(), MpinParam(quoteId = "qt_va_01")) {
            emittedEffect = it
        }

        assertEquals(
            MpinNavEffect.NavigateToVirtualAccountAck("TRX-VA-202612080930120001"),
            emittedEffect,
        )
    }

    @Test
    fun `when onSuccess called with unexpected result    then emits nothing`() = runTest {
        var emittedEffect: MpinNavEffect? = null

        strategy.onSuccess("TRX-VA-202612080930120001", MpinParam(quoteId = "qt_va_01")) {
            emittedEffect = it
        }

        assertNull(emittedEffect)
    }

    @Test
    fun `when onFailed called then returns CustomError with auto clear`() = runTest {
        val result = strategy.onFailed(RuntimeException("M-PIN salah"), MpinParam()) {}

        assertEquals(
            MpinFailureResult.CustomError(
                isError = true,
                errorMessage = "M-PIN salah",
                autoClearErrorMs = 1500L,
            ),
            result,
        )
    }

    @Test
    fun `when onBackPressed called then emits NavigateBack`() {
        var emittedEffect: MpinNavEffect? = null
        val result = strategy.onBackPressed(MpinStep.SINGLE) { emittedEffect = it }

        assertEquals(MpinBackResult.NavigateBack, result)
        assertEquals(MpinNavEffect.NavigateBack, emittedEffect)
    }

    private fun receipt() = VirtualAccountConfirmReceipt(
        detail = VirtualAccountTransactionDetail(
            transactionId = "TRX-VA-202612080930120001",
            referenceNumber = "BSB26120800091827",
            transactionStatus = "SUCCESS",
            transactionTime = "2026-12-08T02:30:12Z",
            sourceAccountName = "Tabungan Pesirah",
            sourceAccountNumberMasked = "•••• 4756",
            serviceName = "Pajak Daerah Belitung",
            categoryName = "Pajak Daerah",
            vaNumber = "905328000123456",
            customerName = "BUDI SANTOSO",
            billAmount = 350_000,
            adminFee = 2_500,
            totalAmount = 352_500,
            currency = "IDR",
            additionalInfo = emptyList(),
            failureMessage = "",
        ),
        saveRecipient = VirtualAccountSavedRecipient(
            requested = true,
            saved = true,
            savedRecipientId = "SAV-883920",
            alias = "Pajak Rumah Belitung",
            reason = "",
        ),
    )
}

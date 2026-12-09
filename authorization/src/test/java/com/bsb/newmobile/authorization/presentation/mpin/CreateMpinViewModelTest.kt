package com.bsb.newmobile.authorization.presentation.mpin

import app.cash.turbine.test
import com.bsb.newmobile.authorization.MainCoroutineRule
import com.bsb.newmobile.authorization.domain.model.Customer
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.usecase.CreateMpinUseCase
import com.bsb.newmobile.authorization.presentation.mpin.strategy.CreateMpinStrategy
import com.bsb.newmobile.authorization.storage.ActivationStorage
import com.bsb.newmobile.core.exceptions.ApiException
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.shared.domain.strategy.MpinNavEffect
import com.bsb.newmobile.shared.domain.strategy.MpinStep
import com.bsb.newmobile.shared.domain.strategy.MpinStrategyProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateMpinViewModelTest {

    @get:Rule
    val coroutineRule = MainCoroutineRule()

    private val createMpinUseCase: CreateMpinUseCase = mockk()
    private val activationStorage: ActivationStorage = mockk(relaxed = true)
    private lateinit var viewModel: MpinViewModel

    private val mpinData = MpinData(
        activated = true,
        accessToken = "acc",
        refreshToken = "ref",
        expiresIn = 900,
        customer = Customer("Robet", "0813 **** 5566"),
        biometricEnabled = false,
        loginPinEnabled = false
    )

    @Before
    fun setUp() {
        val strategy = CreateMpinStrategy(createMpinUseCase, activationStorage)
        val provider = MpinStrategyProvider(setOf(strategy))
        viewModel = MpinViewModel(provider)
        viewModel.onIntent(MpinIntent.Init(MpinPurpose.CREATE_MPIN))
    }

    private fun enterPin(pin: String) {
        pin.forEach { viewModel.onIntent(MpinIntent.OnNumberClick(it.toString())) }
    }

    @Test
    fun `when number clicked then currentPin is updated`() = runTest {
        viewModel.onIntent(MpinIntent.OnNumberClick("1"))
        viewModel.onIntent(MpinIntent.OnNumberClick("2"))

        assertEquals("12", viewModel.state.value.currentPin)
        assertEquals(2, viewModel.state.value.pinLength)
    }

    @Test
    fun `when delete clicked then last digit is removed`() = runTest {
        viewModel.onIntent(MpinIntent.OnNumberClick("1"))
        viewModel.onIntent(MpinIntent.OnNumberClick("2"))

        viewModel.onIntent(MpinIntent.OnDeleteClick)

        assertEquals("1", viewModel.state.value.currentPin)
    }

    @Test
    fun `when 6 valid digits entered in CREATE step then advances to CONFIRM step`() = runTest {
        enterPin("839152")
        advanceTimeBy(300)

        assertEquals(MpinStep.CONFIRM, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.currentPin)
        assertEquals("839152", viewModel.state.value.createdPin)
    }

    @Test
    fun `when weak PIN entered in CREATE step then stays in CREATE step and shows weak pin error`() = runTest {
        enterPin("123456")

        assertEquals(MpinStep.CREATE, viewModel.state.value.step)
        assertTrue(viewModel.state.value.isError)
        assertEquals(
            "PIN tidak boleh berupa angka berurutan, angka yang sama, nomor telepon atau tanggal lahir. Silakan buat PIN yang lebih aman.",
            viewModel.state.value.errorMessage
        )
    }

    @Test
    fun `when matching 6 digits entered in CONFIRM step then calls CreateMpinUseCase and succeeds`() = runTest {
        coEvery { createMpinUseCase("839152") } returns mpinData
        enterPin("839152")
        advanceTimeBy(300)

        viewModel.effect.test {
            enterPin("839152")

            assertEquals(MpinNavEffect.OnCreateMpinSuccess, awaitItem())
            assertTrue(viewModel.state.value.isSuccess)
            assertFalse(viewModel.state.value.isKeypadEnabled)
        }
        coVerify(exactly = 1) { createMpinUseCase("839152") }
        coVerify(exactly = 1) { activationStorage.setActivated(true) }
    }

    @Test
    fun `given CreateMpinUseCase fails when PIN confirmed then returns to CREATE step and shows snackbar`() = runTest {
        coEvery { createMpinUseCase("839152") } throws ApiException(
            httpStatusCode = 400,
            code = "E_PIN_3",
            message = "Pola PIN lemah"
        )
        enterPin("839152")
        advanceTimeBy(300)

        viewModel.effect.test {
            enterPin("839152")

            val effect = awaitItem() as MpinNavEffect.ShowSnackbar
            assertEquals("Pola PIN lemah", effect.message)
        }
        assertEquals(MpinStep.CREATE, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.createdPin)
        assertFalse(viewModel.state.value.isSuccess)
        assertTrue(viewModel.state.value.isKeypadEnabled)
    }

    @Test
    fun `when mismatching 6 digits entered in CONFIRM step then shows pin error`() = runTest {
        enterPin("839152")
        advanceTimeBy(300)

        enterPin("592741")

        assertTrue(viewModel.state.value.isError)
        assertEquals(6, viewModel.state.value.pinLength)
        assertEquals(MpinStep.CONFIRM, viewModel.state.value.step)
        coVerify(exactly = 0) { createMpinUseCase(any()) }
    }

    @Test
    fun `given pin mismatch when next number clicked then starts a fresh entry`() = runTest {
        enterPin("839152")
        advanceTimeBy(300)
        enterPin("592741")

        viewModel.onIntent(MpinIntent.OnNumberClick("1"))

        assertFalse(viewModel.state.value.isError)
        assertEquals("1", viewModel.state.value.currentPin)
    }

    @Test
    fun `when back clicked in CONFIRM step then returns to CREATE step`() = runTest {
        enterPin("839152")
        advanceTimeBy(300)
        assertEquals(MpinStep.CONFIRM, viewModel.state.value.step)

        viewModel.onIntent(MpinIntent.OnBackClick)

        assertEquals(MpinStep.CREATE, viewModel.state.value.step)
        assertEquals("", viewModel.state.value.currentPin)
        assertEquals("", viewModel.state.value.createdPin)
    }

    @Test
    fun `when back clicked in CREATE step then shows cancel activation sheet`() = runTest {
        viewModel.onIntent(MpinIntent.OnBackClick)

        assertTrue(viewModel.state.value.isCancelActivationSheetVisible)
    }

    @Test
    fun `when cancel activation dismissed then hides sheet without navigating`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(MpinIntent.OnBackClick)

            viewModel.onIntent(MpinIntent.OnCancelActivationDismiss)

            assertFalse(viewModel.state.value.isCancelActivationSheetVisible)
            expectNoEvents()
        }
    }

    @Test
    fun `when cancel activation confirmed then hides sheet and navigates to input phone number`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(MpinIntent.OnBackClick)

            viewModel.onIntent(MpinIntent.OnCancelActivationConfirm)

            assertEquals(MpinNavEffect.NavigateToInputPhoneNumber, awaitItem())
            assertFalse(viewModel.state.value.isCancelActivationSheetVisible)
        }
    }

    @Test
    fun `when dismiss banner clicked in CREATE step then isCreateBannerVisible is false`() = runTest {
        assertTrue(viewModel.state.value.isCreateBannerVisible)

        viewModel.onIntent(MpinIntent.OnDismissBanner)

        assertFalse(viewModel.state.value.isCreateBannerVisible)
    }
}

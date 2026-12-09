package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.SetLoginPinData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class LoginPinUseCasesImplTest {

    private val setLoginPinUseCase: SetLoginPinUseCase = mockk()
    private val loginWithPinUseCase: LoginWithPinUseCase = mockk(relaxed = true)

    @Test
    fun `given api enables PIN when create invoked then succeeds`() = runTest {
        coEvery { setLoginPinUseCase("123456") } returns SetLoginPinData(loginPinEnabled = true)

        CreateLoginPinUseCaseImpl(setLoginPinUseCase)("123456")

        coVerify(exactly = 1) { setLoginPinUseCase("123456") }
    }

    @Test
    fun `given api reports PIN not enabled when create invoked then throws`() {
        coEvery { setLoginPinUseCase(any()) } returns SetLoginPinData(loginPinEnabled = false)

        assertThrows(IllegalStateException::class.java) {
            runTest { CreateLoginPinUseCaseImpl(setLoginPinUseCase)("123456") }
        }
    }

    @Test
    fun `when verify invoked then logs in with PIN`() = runTest {
        VerifyLoginPinUseCaseImpl(loginWithPinUseCase)("123456")

        coVerify(exactly = 1) { loginWithPinUseCase("123456") }
    }
}

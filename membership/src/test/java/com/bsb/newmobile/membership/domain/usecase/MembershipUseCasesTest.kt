package com.bsb.newmobile.membership.domain.usecase

import com.bsb.newmobile.membership.domain.model.CreateCredentialsData
import com.bsb.newmobile.membership.domain.model.Customer
import com.bsb.newmobile.membership.domain.model.LoginData
import com.bsb.newmobile.membership.domain.model.SetLoginPinData
import com.bsb.newmobile.membership.domain.repository.MembershipRepository
import com.bsb.newmobile.shared.domain.usecase.GenerateAnonymousTokenUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MembershipUseCasesTest {

    private val repository: MembershipRepository = mockk()
    private val generateAnonymousTokenUseCase: GenerateAnonymousTokenUseCase = mockk()

    private lateinit var loginWithPasswordUseCase: LoginWithPasswordUseCaseImpl
    private lateinit var loginWithPinUseCase: LoginWithPinUseCaseImpl
    private lateinit var loginWithBiometricUseCase: LoginWithBiometricUseCaseImpl
    private lateinit var setLoginPinUseCase: SetLoginPinUseCaseImpl
    private lateinit var createCredentialsUseCase: CreateCredentialsUseCaseImpl

    @Before
    fun setUp() {
        loginWithPasswordUseCase = LoginWithPasswordUseCaseImpl(repository)
        loginWithPinUseCase = LoginWithPinUseCaseImpl(repository)
        loginWithBiometricUseCase = LoginWithBiometricUseCaseImpl(repository)
        setLoginPinUseCase = SetLoginPinUseCaseImpl(repository)
        createCredentialsUseCase = CreateCredentialsUseCaseImpl(repository)
    }

    @Test
    fun `when LoginWithPasswordUseCase invoked then delegates to repository`() = runTest {
        val expectedData = LoginData(
            accessToken = "acc",
            refreshToken = "ref",
            expiresIn = 900,
            customer = Customer("Robet", "0813 **** 5566"),
            biometricEnabled = false,
            loginPinEnabled = false
        )
        coEvery { repository.loginWithPassword("robet01", "password123") } returns expectedData

        val result = loginWithPasswordUseCase("robet01", "password123")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.loginWithPassword("robet01", "password123") }
    }

    @Test
    fun `when LoginWithPinUseCase invoked then delegates to repository`() = runTest {
        val expectedData = LoginData(
            accessToken = "acc",
            refreshToken = "ref",
            expiresIn = 900,
            customer = Customer("Robet", "0813 **** 5566"),
            biometricEnabled = false,
            loginPinEnabled = true
        )
        coEvery { repository.loginWithPin("246813") } returns expectedData

        val result = loginWithPinUseCase("246813")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.loginWithPin("246813") }
    }

    @Test
    fun `when LoginWithBiometricUseCase invoked then delegates to repository`() = runTest {
        val expectedData = LoginData(
            accessToken = "acc",
            refreshToken = "ref",
            expiresIn = 900,
            customer = Customer("Robet", "0813 **** 5566"),
            biometricEnabled = true,
            loginPinEnabled = false
        )
        coEvery { repository.loginWithBiometric("time", "nonce", "sig") } returns expectedData

        val result = loginWithBiometricUseCase("time", "nonce", "sig")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.loginWithBiometric("time", "nonce", "sig") }
    }

    @Test
    fun `when SetLoginPinUseCase invoked then delegates to repository`() = runTest {
        val expectedData = SetLoginPinData(loginPinEnabled = true)
        coEvery { repository.setLoginPin("246813") } returns expectedData

        val result = setLoginPinUseCase("246813")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.setLoginPin("246813") }
    }

    @Test
    fun `when CreateCredentialsUseCase invoked then delegates to repository`() = runTest {
        val expectedData = CreateCredentialsData(userId = "robet01")
        coEvery { repository.createCredentials("robet01", "Rahasia123!") } returns expectedData

        val result = createCredentialsUseCase("robet01", "Rahasia123!")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.createCredentials("robet01", "Rahasia123!") }
    }
}

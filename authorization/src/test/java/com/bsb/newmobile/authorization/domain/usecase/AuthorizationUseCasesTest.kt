package com.bsb.newmobile.authorization.domain.usecase

import com.bsb.newmobile.authorization.domain.model.BiometricData
import com.bsb.newmobile.authorization.domain.model.Customer
import com.bsb.newmobile.authorization.domain.model.MpinData
import com.bsb.newmobile.authorization.domain.repository.AuthorizationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AuthorizationUseCasesTest {

    private val repository: AuthorizationRepository = mockk()

    private lateinit var createMpinUseCase: CreateMpinUseCaseImpl
    private lateinit var enableBiometricUseCase: EnableBiometricUseCaseImpl
    private lateinit var disableBiometricUseCase: DisableBiometricUseCaseImpl

    @Before
    fun setUp() {
        createMpinUseCase = CreateMpinUseCaseImpl(repository)
        enableBiometricUseCase = EnableBiometricUseCaseImpl(repository)
        disableBiometricUseCase = DisableBiometricUseCaseImpl(repository)
    }

    @Test
    fun `when CreateMpinUseCase invoked then delegates to repository`() = runTest {
        val expectedData = MpinData(
            activated = true,
            accessToken = "acc",
            refreshToken = "ref",
            expiresIn = 900,
            customer = Customer("Robet", "0813 **** 5566"),
            biometricEnabled = false,
            loginPinEnabled = false
        )
        coEvery { repository.createMpin("135790") } returns expectedData

        val result = createMpinUseCase("135790")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.createMpin("135790") }
    }

    @Test
    fun `when EnableBiometricUseCase invoked then delegates to repository`() = runTest {
        val expectedData = BiometricData(biometricEnabled = true)
        coEvery { repository.enableBiometric("pubKey", "ES256", "FACE") } returns expectedData

        val result = enableBiometricUseCase("pubKey", "ES256", "FACE")
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.enableBiometric("pubKey", "ES256", "FACE") }
    }

    @Test
    fun `when DisableBiometricUseCase invoked then delegates to repository`() = runTest {
        val expectedData = BiometricData(biometricEnabled = false)
        coEvery { repository.disableBiometric() } returns expectedData

        val result = disableBiometricUseCase()
        assertEquals(expectedData, result)
        coVerify(exactly = 1) { repository.disableBiometric() }
    }
}

package com.bsb.newmobile.authorization.data.mapper

import com.bsb.newmobile.authorization.data.model.response.BiometricDataResponse
import com.bsb.newmobile.authorization.data.model.response.CustomerResponse
import com.bsb.newmobile.authorization.data.model.response.MpinDataResponse
import com.bsb.newmobile.authorization.data.model.response.OtpDataResponse
import com.bsb.newmobile.authorization.data.model.response.VerifyOtpDataResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthorizationMapperTest {

    @Test
    fun `given valid OtpDataResponse when toDomain called then returns matching OtpData`() {
        val response = OtpDataResponse(
            otpRef = "otp_12345",
            maskedPhone = "0812 **** 2331",
            expiresIn = 300,
            resendIn = 60
        )
        val domain = response.toDomain()
        assertEquals("otp_12345", domain.otpRef)
        assertEquals("0812 **** 2331", domain.maskedPhone)
        assertEquals(300, domain.expiresIn)
        assertEquals(60, domain.resendIn)
    }

    @Test
    fun `given valid VerifyOtpDataResponse when toDomain called then returns matching VerifyOtpData`() {
        val response = VerifyOtpDataResponse(
            activationToken = "act_token_123",
            expiresIn = 600,
            userId = "robet01"
        )
        val domain = response.toDomain()
        assertEquals("act_token_123", domain.activationToken)
        assertEquals(600, domain.expiresIn)
        assertEquals("robet01", domain.userId)
    }

    @Test
    fun `given valid MpinDataResponse when toDomain called then returns matching MpinData`() {
        val response = MpinDataResponse(
            activated = true,
            accessToken = "access_token_123",
            refreshToken = "refresh_token_456",
            expiresIn = 900,
            customer = CustomerResponse(name = "Robet", maskedPhone = "0813 **** 5566"),
            biometricEnabled = false,
            loginPinEnabled = false
        )
        val domain = response.toDomain()
        assertEquals(true, domain.activated)
        assertEquals("access_token_123", domain.accessToken)
        assertEquals("refresh_token_456", domain.refreshToken)
        assertEquals(900, domain.expiresIn)
        assertEquals("Robet", domain.customer.name)
        assertEquals("0813 **** 5566", domain.customer.maskedPhone)
        assertEquals(false, domain.biometricEnabled)
        assertEquals(false, domain.loginPinEnabled)
    }

    @Test
    fun `given valid BiometricDataResponse when toDomain called then returns matching BiometricData`() {
        val response = BiometricDataResponse(biometricEnabled = true)
        val domain = response.toDomain()
        assertEquals(true, domain.biometricEnabled)
    }
}

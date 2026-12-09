package com.bsb.newmobile.membership.data.mapper

import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.CustomerResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class MembershipMapperTest {

    @Test
    fun `given valid LoginDataResponse when toDomain called then returns matching LoginData`() {
        val response = LoginDataResponse(
            accessToken = "access_token_123",
            refreshToken = "refresh_token_456",
            expiresIn = 900,
            customer = CustomerResponse(name = "Robet", maskedPhone = "0813 **** 5566"),
            biometricEnabled = false,
            loginPinEnabled = true
        )
        val domain = response.toDomain()
        assertEquals("access_token_123", domain.accessToken)
        assertEquals("refresh_token_456", domain.refreshToken)
        assertEquals(900, domain.expiresIn)
        assertEquals("Robet", domain.customer.name)
        assertEquals("0813 **** 5566", domain.customer.maskedPhone)
        assertEquals(false, domain.biometricEnabled)
        assertEquals(true, domain.loginPinEnabled)
    }

    @Test
    fun `given valid SetLoginPinDataResponse when toDomain called then returns matching SetLoginPinData`() {
        val response = SetLoginPinDataResponse(loginPinEnabled = true)
        val domain = response.toDomain()
        assertEquals(true, domain.loginPinEnabled)
    }

    @Test
    fun `given valid CreateCredentialsDataResponse when toDomain called then returns matching CreateCredentialsData`() {
        val response = CreateCredentialsDataResponse(userId = "robet01")
        val domain = response.toDomain()
        assertEquals("robet01", domain.userId)
    }
}

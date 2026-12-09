package com.bsb.newmobile.shared.data.mapper

import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountMapperTest {

    @Test
    fun `when SetPrimaryAccountResponse mapped to domain then maps correctly`() {
        val response = SetPrimaryAccountResponse(
            accountNumber = "1988877165",
            isPrimary = true,
        )

        val domain = response.toDomain()

        assertEquals("1988877165", domain.accountNumber)
        assertTrue(domain.isPrimary)
    }

    @Test
    fun `when UserAccountItemResponse has isTransferable then maps value to domain`() {
        assertTrue(UserAccountItemResponse(isTransferable = true).toDomain().isTransferable)
        assertFalse(UserAccountItemResponse(isTransferable = false).toDomain().isTransferable)
    }

    @Test
    fun `when UserAccountItemResponse has no isTransferable then defaults to transferable`() {
        assertTrue(UserAccountItemResponse(isTransferable = null).toDomain().isTransferable)
    }
}


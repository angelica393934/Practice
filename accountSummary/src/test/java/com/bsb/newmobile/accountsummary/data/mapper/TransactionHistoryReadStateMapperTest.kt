package com.bsb.newmobile.accountsummary.data.mapper

import com.bsb.newmobile.shared.data.model.response.TransactionItemResponse
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionHistoryReadStateMapperTest {

    private val response = TransactionItemResponse(id = "1", direction = "DEBIT", amount = "1")

    @Test
    fun `isRead passes through and defaults to read`() {
        assertFalse(response.copy(isRead = false).toDomain().isRead)
        assertTrue(response.copy(isRead = true).toDomain().isRead)
        assertTrue(response.toDomain().isRead)
    }
}

package com.bsb.newmobile.transaction.data.model.request

import com.bsb.newmobile.core.utils.AppJson
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class VirtualAccountQuoteRequestTest {

    @Test
    fun `given quote request then amounts are sent as two-decimal strings`() {
        val request = VirtualAccountQuoteRequest(
            inquiryId = "INQ-1",
            sourceAccountNumber = "1400955804",
            expectedBillAmount = 350_000L,
            expectedAdminFee = 0L,
            expectedTotalAmount = 350_000L,
            saveRecipient = VirtualAccountQuoteSaveRecipientRequest(enabled = false),
        )

        val json = AppJson.encodeToJsonElement(request).jsonObject

        // JsonPrimitive equality also checks that the value is a string, not a number
        assertEquals(JsonPrimitive("350000.00"), json["expectedBillAmount"])
        assertEquals(JsonPrimitive("0.00"), json["expectedAdminFee"])
        assertEquals(JsonPrimitive("350000.00"), json["expectedTotalAmount"])
    }
}

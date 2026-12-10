package com.bsb.newmobile.transaction.data.mapper

import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFormatResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountTransactionResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionMapperTest {

    @Test
    fun `given categories then keeps only active ones sorted by displayOrder`() {
        val response = VirtualAccountCategoriesResponse(
            categories = listOf(
                category(id = "CAT_B", order = 2),
                category(id = "CAT_INACTIVE", order = 0, isActive = false),
                category(id = "CAT_A", order = 1),
                category(id = "CAT_NULL_ACTIVE", order = 3, isActive = null),
            )
        )

        val result = response.toDomain()

        assertEquals(listOf("CAT_A", "CAT_B"), result.map { it.id })
    }

    @Test
    fun `given category without id or name then it is dropped`() {
        val response = VirtualAccountCategoriesResponse(
            categories = listOf(
                category(id = "", order = 1),
                category(id = "CAT_NO_NAME", order = 2, name = " "),
                category(id = "CAT_OK", order = 3),
            )
        )

        assertEquals(listOf("CAT_OK"), response.toDomain().map { it.id })
    }

    @Test
    fun `given missing displayOrder and iconUrl then category goes last with empty icon`() {
        val response = VirtualAccountCategoriesResponse(
            categories = listOf(
                VirtualAccountCategoryResponse(categoryId = "CAT_NO_ORDER", name = "No Order", isActive = true),
                category(id = "CAT_FIRST", order = 1),
            )
        )

        val result = response.toDomain()

        assertEquals(listOf("CAT_FIRST", "CAT_NO_ORDER"), result.map { it.id })
        assertEquals("", result.last().iconUrl)
    }

    @Test
    fun `given null response then returns empty list`() {
        val response: VirtualAccountCategoriesResponse? = null

        assertTrue(response.toDomain().isEmpty())
    }

    @Test
    fun `given full service then maps every field`() {
        val response = VirtualAccountResponse(
            serviceCode = "VA_PAJAK_BELITUNG",
            name = "Pajak Daerah Belitung",
            categoryId = "CAT_PAJAK_DAERAH",
            categoryName = "Pajak Daerah",
            logoUrl = "https://cdn.example.com/belitung.png",
            vaFormat = VirtualAccountFormatResponse(
                prefixCode = "90532",
                fullNumberLengths = listOf(15),
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
                stripPrefixOnceOnly = true,
                inputHint = "Masukkan 10 digit nomor pelanggan",
            ),
            billingModeHint = "FIXED",
        )

        val result = requireNotNull(response.toDomain())

        assertEquals("VA_PAJAK_BELITUNG", result.serviceCode)
        assertEquals("Pajak Daerah", result.categoryName)
        assertEquals("90532", result.format.prefixCode)
        assertEquals(listOf(15), result.format.fullNumberLengths)
        assertTrue(result.format.stripPrefixOnceOnly)
        assertEquals("FIXED", result.billingModeHint)
        assertNull(result.minAmount)
    }

    @Test
    fun `given service without categoryName or vaFormat then falls back to categoryId and empty format`() {
        val response = VirtualAccountResponse(serviceCode = "VA_X", name = "X", categoryId = "CAT_X")

        val result = requireNotNull(response.toDomain())

        assertEquals("CAT_X", result.categoryName)
        assertEquals("", result.format.prefixCode)
        assertTrue(result.format.fullNumberLengths.isEmpty())
    }

    @Test
    fun `given service without code or name then it is dropped`() {
        assertNull(VirtualAccountResponse(serviceCode = "", name = "X").toDomain())
        assertNull(VirtualAccountResponse(serviceCode = "VA_X", name = null).toDomain())
    }

    @Test
    fun `given VA label in fullVaNumber then keeps only the digits`() {
        val result = transaction(fullVaNumber = "VA 905328000123456").toDomain()

        assertEquals("905328000123456", result?.vaNumber)
    }

    @Test
    fun `given fullVaNumber without label then keeps it`() {
        val result = transaction(fullVaNumber = "905328000123456").toDomain()

        assertEquals("905328000123456", result?.vaNumber)
    }

    @Test
    fun `given missing id, service or VA number then drops the transaction`() {
        val response = VirtualAccountRecentTransactionsResponse(
            data = listOf(
                transaction(transactionId = "TRX-1"),
                transaction(transactionId = null),
                transaction(transactionId = "TRX-3", serviceName = " "),
                transaction(transactionId = "TRX-4", fullVaNumber = "VA "),
            )
        )

        assertEquals(listOf("TRX-1"), response.toDomain().map { it.transactionId })
    }

    @Test
    fun `given missing optional fields then uses safe defaults`() {
        val result =
            transaction(canPayAgain = null).copy(billAmount = null, logoUrl = null).toDomain()

        assertFalse(requireNotNull(result).canPayAgain)
        assertEquals(0L, result.billAmount)
        assertEquals("", result.logoUrl)
    }

    @Test
    fun `given null transactions response or missing serviceCode then returns nothing`() {
        val response: VirtualAccountRecentTransactionsResponse? = null

        assertEquals(emptyList<Any>(), response.toDomain())
        assertNull(transaction(serviceCode = null).toDomain())
    }

    private fun category(
        id: String,
        order: Int,
        name: String = "Name $id",
        isActive: Boolean? = true,
    ) = VirtualAccountCategoryResponse(
        categoryId = id,
        name = name,
        iconUrl = "https://cdn.example.com/$id.png",
        displayOrder = order,
        isActive = isActive,
    )

    private fun transaction(
        transactionId: String? = "TRX-VA-1",
        serviceCode: String? = "VA_PAJAK_BELITUNG",
        serviceName: String? = "Pajak Daerah Belitung",
        fullVaNumber: String? = "VA 905328000123456",
        canPayAgain: Boolean? = true,
    ) = VirtualAccountTransactionResponse(
        transactionId = transactionId,
        transactionStatus = "SUCCESS",
        transactionTime = "2026-12-08T02:30:12Z",
        serviceCode = serviceCode,
        serviceName = serviceName,
        categoryName = "Pajak Daerah",
        logoUrl = "https://cdn.example.com/belitung.png",
        fullVaNumber = fullVaNumber,
        customerName = "BUDI SANTOSO",
        billAmount = 350_000,
        adminFee = 2_500,
        totalAmount = 352_500,
        currency = "IDR",
        canPayAgain = canPayAgain,
    )
}

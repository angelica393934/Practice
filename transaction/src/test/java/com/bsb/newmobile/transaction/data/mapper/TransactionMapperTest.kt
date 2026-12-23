package com.bsb.newmobile.transaction.data.mapper

import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAdditionalInfoResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountAmountsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoriesResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountCategoryResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountConfirmResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountFormatResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecentTransactionsResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountRecipientResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSaveRecipientResultResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSourceAccountResponse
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
    fun `given fullVaNumber then the first five digits are the prefix`() {
        val result = requireNotNull(transaction(fullVaNumber = "VA 905328000123456").toDomain())

        assertEquals("90532", result.prefixCode)
        assertEquals("8000123456", result.subscriberNumber)
    }

    @Test
    fun `given missing id, service or VA number then drops the transaction`() {
        val response = VirtualAccountRecentTransactionsResponse(
            items = listOf(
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

    @Test
    fun `given full confirm response then maps the receipt and the saved recipient`() {
        val result = confirmResponse().toDomain(requestedId = "qt_va_01")

        assertEquals("TRX-VA-202612080930120001", result.detail.transactionId)
        assertEquals("Tabungan Pesirah", result.detail.sourceAccountName)
        assertEquals("905328000123456", result.detail.vaNumber)
        assertEquals(352_500L, result.detail.totalAmount)
        assertEquals(3, result.detail.additionalInfo.size)
        assertTrue(result.saveRecipient.requested)
        assertTrue(result.saveRecipient.saved)
        assertEquals("SAV-883920", result.saveRecipient.savedRecipientId)
        assertEquals("Pajak Rumah Belitung", result.saveRecipient.alias)
        assertEquals("", result.saveRecipient.reason)
    }

    @Test
    fun `given confirm response without id or save result then falls back to requested id`() {
        val result = confirmResponse(
            transactionId = " ",
            saveRecipientResult = null,
        ).toDomain(requestedId = "qt_va_01")

        assertEquals("qt_va_01", result.detail.transactionId)
        assertFalse(result.saveRecipient.requested)
        assertFalse(result.saveRecipient.saved)
        assertEquals("", result.saveRecipient.savedRecipientId)
        assertEquals("", result.saveRecipient.alias)
    }

    @Test
    fun `given full saved item then maps every field`() {
        val result = requireNotNull(savedItem(fullVaNumber = "VA 905328000123456").toDomain())

        assertEquals("SAV-883920", result.savedRecipientId)
        assertEquals("Pajak Rumah Belitung", result.alias)
        assertEquals("VA_PAJAK_BELITUNG", result.serviceCode)
        assertEquals("Pajak Daerah Belitung", result.serviceName)
        assertEquals("CAT_PAJAK_DAERAH", result.categoryId)
        assertEquals("Pajak Daerah", result.categoryName)
        assertEquals("905328000123456", result.vaNumber)
        assertEquals("90532", result.prefixCode)
        assertEquals("8000123456", result.subscriberNumber)
        assertEquals("BUDI SANTOSO", result.customerName)
        assertEquals("BILL-BLT-202612-8821", result.billerReference)
        assertEquals("90532", result.format.prefixCode)
        assertEquals(listOf(15), result.format.fullNumberLengths)
        assertTrue(result.format.stripPrefixOnceOnly)
        assertEquals("", result.logoUrl)
    }

    @Test
    fun `given saved item without alias or optional fields then falls back safely`() {
        val result = requireNotNull(
            savedItem(
                alias = " ",
                serviceName = "Pajak Daerah Belitung",
                categoryName = null,
                vaFormat = null,
                billerReference = null,
            ).toDomain()
        )

        assertEquals("Pajak Daerah Belitung", result.alias)
        assertEquals("CAT_PAJAK_DAERAH", result.categoryName)
        assertEquals("", result.billerReference)
        assertEquals("", result.format.prefixCode)
        assertTrue(result.format.fullNumberLengths.isEmpty())
    }

    @Test
    fun `given saved item missing id, VA number, or both alias and serviceName then drops it`() {
        assertNull(savedItem(savedRecipientId = " ").toDomain())
        assertNull(savedItem(fullVaNumber = "VA ").toDomain())
        assertNull(savedItem(alias = null, serviceName = " ").toDomain())
    }

    private fun confirmResponse(
        transactionId: String? = "TRX-VA-202612080930120001",
        saveRecipientResult: VirtualAccountSaveRecipientResultResponse? =
            VirtualAccountSaveRecipientResultResponse(
                requested = true,
                saved = true,
                savedRecipientId = "SAV-883920",
                alias = "Pajak Rumah Belitung",
            ),
    ) = VirtualAccountConfirmResponse(
        transactionId = transactionId,
        idempotencyKey = "b2e4d890-4a12-4c91-a31e-7a991c0d1122",
        referenceNumber = "BSB26120800091827",
        transactionStatus = "SUCCESS",
        transactionTime = "2026-12-08T02:30:12Z",
        sourceAccount = VirtualAccountSourceAccountResponse(
            accountId = "ACC-1029384756",
            accountName = "Tabungan Pesirah",
            accountNumberMasked = "•••• 4756",
        ),
        recipient = VirtualAccountRecipientResponse(
            serviceCode = "VA_PAJAK_BELITUNG",
            serviceName = "Pajak Daerah Belitung",
            categoryName = "Pajak Daerah",
            fullVaNumber = "905328000123456",
            customerName = "BUDI SANTOSO",
        ),
        amounts = VirtualAccountAmountsResponse(
            currency = "IDR",
            billAmount = 350_000,
            adminFee = 2_500,
            totalAmount = 352_500,
        ),
        additionalInfo = listOf(
            VirtualAccountAdditionalInfoResponse(label = "Jenis Pajak", value = "PBB-P2"),
            VirtualAccountAdditionalInfoResponse(label = "Masa Pajak", value = "2026"),
            VirtualAccountAdditionalInfoResponse(label = "NTPD", value = "1902261208000123"),
        ),
        saveRecipientResult = saveRecipientResult,
    )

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

    private fun savedItem(
        savedRecipientId: String? = "SAV-883920",
        alias: String? = "Pajak Rumah Belitung",
        serviceName: String? = "Pajak Daerah Belitung",
        categoryName: String? = "Pajak Daerah",
        fullVaNumber: String? = "905328000123456",
        billerReference: String? = "BILL-BLT-202612-8821",
        vaFormat: VirtualAccountFormatResponse? = VirtualAccountFormatResponse(
            prefixCode = "90532",
            fullNumberLengths = listOf(15),
            subscriberNumberMinLength = 10,
            subscriberNumberMaxLength = 10,
            stripPrefixOnceOnly = true,
            inputHint = "Masukkan 10 digit nomor pelanggan",
        ),
    ) = VirtualAccountSavedItemResponse(
        savedRecipientId = savedRecipientId,
        alias = alias,
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = serviceName,
        categoryId = "CAT_PAJAK_DAERAH",
        categoryName = categoryName,
        fullVaNumber = fullVaNumber,
        prefixCode = "90532",
        subscriberNumber = "8000123456",
        customerName = "BUDI SANTOSO",
        billerReference = billerReference,
        vaFormat = vaFormat,
    )
}

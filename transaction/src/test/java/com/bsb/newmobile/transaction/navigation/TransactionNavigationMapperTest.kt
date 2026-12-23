package com.bsb.newmobile.transaction.navigation

import com.bsb.newmobile.navigation.destination.MpinDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountAckDestination
import com.bsb.newmobile.navigation.destination.VirtualAccountPayAgain
import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import com.bsb.newmobile.transaction.domain.model.VirtualAccountFormat
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionNavigationMapperTest {

    @Test
    fun `toVirtualAccountInputDestination maps full saved item fields`() {
        val item = savedItem()

        val destination = item.toVirtualAccountInputDestination()

        assertEquals(
            VirtualAccountInputDestination(
                serviceCode = "VA_PAJAK_BELITUNG",
                serviceName = "Pajak Daerah Belitung",
                logoUrl = "https://cdn.example.com/va.png",
                categoryIconUrl = "https://cdn.example.com/category.png",
                prefixCode = "90532",
                subscriberNumberMinLength = 10,
                subscriberNumberMaxLength = 10,
                subscriberNumber = "8000123456",
                savedRecipientId = "SAV-883920",
            ),
            destination,
        )
    }

    @Test
    fun `toVirtualAccountInputDestination falls back to format prefix, vaNumber suffix, and alias`() {
        val item = savedItem(
            serviceName = " ",
            prefixCode = "",
            subscriberNumber = "",
            vaNumber = "905328000123456",
        )

        val destination = item.toVirtualAccountInputDestination()

        assertEquals("Pajak Rumah Belitung", destination.serviceName)
        assertEquals("90532", destination.prefixCode)
        assertEquals("8000123456", destination.subscriberNumber)
        assertEquals("SAV-883920", destination.savedRecipientId)
    }

    @Test
    fun `toVirtualAccountAckDestination carries what pay again prefills`() {
        val destination = transaction(canPayAgain = true).toVirtualAccountAckDestination()

        assertEquals(
            VirtualAccountAckDestination(
                transactionId = "TRX-1",
                isFromMpin = false,
                payAgain = payAgain,
            ),
            destination,
        )
    }

    @Test
    fun `toVirtualAccountAckDestination hides pay again when the transaction can't be paid again`() {
        val destination = transaction(canPayAgain = false).toVirtualAccountAckDestination()

        assertNull(destination.payAgain)
    }

    @Test
    fun `pay again maps to a prefilled input without a saved recipient`() {
        assertEquals(
            VirtualAccountInputDestination(
                serviceCode = "VA_PAJAK_BELITUNG",
                serviceName = "Pajak Daerah Belitung",
                logoUrl = "https://cdn.example.com/va.png",
                prefixCode = "90532",
                subscriberNumber = "8000123456",
                savedRecipientId = null,
            ),
            payAgain.toVirtualAccountInputDestination(),
        )
    }

    @Test
    fun `payment detail maps to the virtual account mpin with quote, inquiry and alias`() {
        val destination = VirtualAccountPaymentDetailDestination(
            inquiryId = "INQ-1",
            serviceCode = "VA_PAJAK_BELITUNG",
            serviceName = "Pajak Daerah Belitung",
            fullVaNumber = "905328000123456",
            alias = "Pajak Rumah Belitung",
        )

        assertEquals(
            MpinDestination(
                purpose = MpinPurpose.VIRTUAL_ACCOUNT,
                quoteId = "CHK-1",
                alias = "Pajak Rumah Belitung",
                inquiryId = "INQ-1",
            ),
            destination.toMpinDestination(quoteId = "CHK-1"),
        )
    }

    private val payAgain = VirtualAccountPayAgain(
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        logoUrl = "https://cdn.example.com/va.png",
        prefixCode = "90532",
        subscriberNumber = "8000123456",
    )

    private fun transaction(canPayAgain: Boolean) = VirtualAccountTransaction(
        transactionId = "TRX-1",
        transactionStatus = "SUCCESS",
        transactionTime = "2026-12-08T02:30:12Z",
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = "Pajak Daerah Belitung",
        categoryName = "Pajak Daerah",
        logoUrl = "https://cdn.example.com/va.png",
        vaNumber = "905328000123456",
        prefixCode = "90532",
        subscriberNumber = "8000123456",
        customerName = "BUDI SANTOSO",
        billAmount = 350_000,
        adminFee = 2_500,
        totalAmount = 352_500,
        currency = "IDR",
        canPayAgain = canPayAgain,
    )

    private fun savedItem(
        serviceName: String = "Pajak Daerah Belitung",
        prefixCode: String = "90532",
        subscriberNumber: String = "8000123456",
        vaNumber: String = "905328000123456",
    ) = VirtualAccountSavedItem(
        savedRecipientId = "SAV-883920",
        alias = "Pajak Rumah Belitung",
        serviceCode = "VA_PAJAK_BELITUNG",
        serviceName = serviceName,
        categoryId = "CAT_PAJAK_DAERAH",
        categoryName = "Pajak Daerah",
        vaNumber = vaNumber,
        prefixCode = prefixCode,
        subscriberNumber = subscriberNumber,
        customerName = "BUDI SANTOSO",
        billerReference = "BILL-BLT-202612-8821",
        format = VirtualAccountFormat(
            prefixCode = "90532",
            fullNumberLengths = listOf(15),
            subscriberNumberMinLength = 10,
            subscriberNumberMaxLength = 10,
            stripPrefixOnceOnly = true,
            inputHint = "Masukkan 10 digit nomor pelanggan",
        ),
        logoUrl = "https://cdn.example.com/va.png",
        categoryIconUrl = "https://cdn.example.com/category.png",
    )
}

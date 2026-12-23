package com.bsb.newmobile.transaction.data.model.response

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.core.utils.AppJson
import com.bsb.newmobile.transaction.data.mapper.toDomain
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

// Payloads are trimmed copies of the backend's samples, parsed with the app's own Json
class VirtualAccountResponseParsingTest {

    @Test
    fun `given categories sample then maps every category in order`() {
        val result = AppJson.decodeFromString<BaseResponse<VirtualAccountCategoriesResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{"categories":[
              {"categoryId":"CAT_PAJAK_DAERAH","name":"Pajak Daerah","iconUrl":"https://cdn.example.com/pajak.png","displayOrder":1,"isActive":true},
              {"categoryId":"CAT_TIKET_TRAVEL","name":"Tiket & Travel","iconUrl":"https://cdn.example.com/tiket.png","displayOrder":5,"isActive":true}
            ]}}
            """
        ).result.toDomain()

        assertEquals(listOf("CAT_PAJAK_DAERAH", "CAT_TIKET_TRAVEL"), result.map { it.id })
    }

    @Test
    fun `given VA list with only suggestions then parses them like items`() {
        val response = AppJson.decodeFromString<BaseResponse<VirtualAccountListResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{"items":[],"suggestions":[
              {"serviceCode":"90289","name":"UNSRI","categoryId":"CAT_PENDIDIKAN","categoryName":"Pendidikan",
               "logoUrl":"https://cdn.example.com/unsri.png",
               "vaFormat":{"prefixCode":"90289","fullNumberLengths":[],"subscriberNumberMinLength":1,"subscriberNumberMaxLength":20,
                 "stripPrefixOnceOnly":true,"inputHint":"Masukkan NIM / kode pembayaran"},
               "billingModeHint":"FIXED","openAmountLimits":{"minAmount":"10000.00","maxAmount":"50000000.00"}}
            ],"metadata":{"limit":10,"skip":0,"count":0}}}
            """
        ).result

        val service = response?.suggestions.orEmpty().single().toDomain()

        assertEquals("90289", service?.serviceCode)
        assertEquals("UNSRI", service?.name)
        assertEquals(10_000L, service?.minAmount)
        assertEquals(50_000_000L, service?.maxAmount)
    }

    @Test
    fun `given VA list sample then maps items with null and decimal string limits`() {
        val response = AppJson.decodeFromString<BaseResponse<VirtualAccountListResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{"items":[
              {"serviceCode":"VA_PBB_PALEMBANG","name":"PBB Palembang","categoryId":"CAT_PAJAK_DAERAH","categoryName":"Pajak Daerah",
               "logoUrl":"https://cdn.example.com/palembang.png",
               "vaFormat":{"prefixCode":"90510","fullNumberLengths":[15,18],"subscriberNumberMinLength":10,"subscriberNumberMaxLength":13,
                 "stripPrefixOnceOnly":true,"inputHint":"Masukkan 10-13 digit NOP/nomor pelanggan"},
               "billingModeHint":"FIXED","openAmountLimits":{"minAmount":null,"maxAmount":null}},
              {"serviceCode":"VA_UNSRI_UKT","name":"Universitas Sriwijaya","categoryId":"CAT_PENDIDIKAN","categoryName":"Pendidikan",
               "logoUrl":"https://cdn.example.com/unsri.png","vaFormat":{"prefixCode":"12001","fullNumberLengths":[15]},
               "billingModeHint":"OPEN","openAmountLimits":{"minAmount":"10000.00","maxAmount":"50000000.00"}}
            ],"suggestions":[],"metadata":{"limit":50,"skip":0,"count":2}}}
            """
        ).result

        val services = response?.items.orEmpty().mapNotNull { it.toDomain() }
        assertEquals(listOf("VA_PBB_PALEMBANG", "VA_UNSRI_UKT"), services.map { it.serviceCode })
        assertEquals(listOf(15, 18), services[0].format.fullNumberLengths)
        assertNull(services[0].minAmount)
        assertEquals(10_000L, services[1].minAmount)
        assertEquals(50_000_000L, services[1].maxAmount)
        assertEquals(0, response?.metadata?.skip)
    }

    @Test
    fun `given recent transactions sample then maps decimal string amounts`() {
        val result = AppJson.decodeFromString<BaseResponse<VirtualAccountRecentTransactionsResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{"items":[
              {"transactionId":"TRX-VA-202612071415000002","transactionStatus":"SUCCESS","transactionTime":"2026-12-07T07:15:00Z",
               "serviceCode":"VA_UNSRI_UKT","serviceName":"Universitas Sriwijaya","categoryName":"Pendidikan",
               "logoUrl":"https://cdn.example.com/unsri.png","fullVaNumber":"120010902118220","customerName":"SITI RAHMAWATI",
               "billAmount":"2500000.00","adminFee":"2500.00","totalAmount":"2502500.00","currency":"IDR","canPayAgain":true}
            ],"metadata":{"limit":10,"skip":0,"count":1}}}
            """
        ).result.toDomain().single()

        assertEquals("12001", result.prefixCode)
        assertEquals("0902118220", result.subscriberNumber)
        assertEquals(2_500_000L, result.billAmount)
        assertEquals(2_500L, result.adminFee)
        assertEquals(2_502_500L, result.totalAmount)
    }

    @Test
    fun `given amount as a number then it is read too`() {
        val amounts = AppJson.decodeFromString<VirtualAccountAmountsResponse>(
            """{"billAmount":350000,"adminFee":2500.00}"""
        )

        assertEquals(350_000L, amounts.billAmount)
        assertEquals(2_500L, amounts.adminFee)
        assertNull(amounts.totalAmount)
    }

    @Test
    fun `given unreadable amount then parsing fails instead of returning zero`() {
        assertThrows(SerializationException::class.java) {
            AppJson.decodeFromString<VirtualAccountAmountsResponse>("""{"billAmount":"abc"}""")
        }
    }

    @Test
    fun `given inquiry sample then maps billing, saved state and daily limit`() {
        val result = requireNotNull(
            AppJson.decodeFromString<BaseResponse<VirtualAccountInquiryResponse>>(
                """
                {"success":true,"code":"OK","message":"Success","data":{
                  "inquiryId":"INQ-20261208-00981234","inquiryExpiresAt":"2026-12-08T02:40:00Z","billStatus":"ACTIVE",
                  "recipient":{"serviceCode":"VA_PAJAK_BELITUNG","serviceName":"Pajak Daerah Belitung","categoryId":"CAT_PAJAK_DAERAH",
                    "categoryName":"Pajak Daerah","fullVaNumber":"905328000123456","prefixCode":"90532","subscriberNumber":"8000123456",
                    "customerName":"BUDI SANTOSO","billerReference":"BILL-BLT-202612-8821"},
                  "billing":{"billingType":"FIXED","currency":"IDR","billAmount":"350000.00","adminFee":"2500.00","totalAmount":"352500.00",
                    "minAmount":null,"maxAmount":null,"billExpiresAt":"2026-12-10T16:59:59Z"},
                  "amountComparison":{"hasAmountChanged":false,"previousBillAmount":null,"currentBillAmount":"350000.00"},
                  "additionalInfo":[{"label":"Jenis Pajak","value":"PBB-P2"},{"label":"Masa Pajak","value":"2026"}],
                  "savedRecipientState":{"isAlreadySaved":false,"savedRecipientId":null,"savedAlias":null,"currentSavedCount":14,
                    "maxSavedLimit":20,"canSaveMore":true},
                  "dailyLimitInfo":{"dailyLimit":"50000000.00","usedToday":"1200000.00","remainingDailyLimit":"48800000.00"}}}
                """
            ).result?.toDomain()
        )

        assertEquals("INQ-20261208-00981234", result.inquiryId)
        assertEquals("FIXED", result.billingType)
        assertEquals(350_000L, result.billAmount)
        assertEquals(2_500L, result.adminFee)
        assertEquals(352_500L, result.totalAmount)
        assertNull(result.minAmount)
        assertNull(result.previousBillAmount)
        assertEquals(2, result.additionalInfo.size)
        assertEquals(14, result.savedRecipient.currentSavedCount)
        assertEquals(48_800_000L, result.dailyLimit?.remainingDailyLimit)
    }

    @Test
    fun `given quote sample then maps the verified summary instead of the fallbacks`() {
        val result = requireNotNull(
            AppJson.decodeFromString<BaseResponse<VirtualAccountQuoteResponse>>(
                """
                {"success":true,"code":"OK","message":"Success","data":{
                  "inquiryId":"INQ-20261208-00981234","quoteId":"CHK-91f8e7d6c5b4a321","checkoutExpiresAt":"2026-12-08T02:35:00Z",
                  "idempotencyKey":"b2e4d890-4a12-4c91-a31e-7a991c0d1122","billUnchanged":true,
                  "verifiedSummary":{"billAmount":"350000.00","adminFee":"2500.00","totalAmount":"352500.00","sourceAccountNumberMasked":"•••• 4756"}}}
                """
            ).result?.toDomain(1L, 2L, 3L)
        )

        assertEquals("CHK-91f8e7d6c5b4a321", result.quoteId)
        assertEquals("b2e4d890-4a12-4c91-a31e-7a991c0d1122", result.idempotencyKey)
        assertEquals(350_000L, result.billAmount)
        assertEquals(2_500L, result.adminFee)
        assertEquals(352_500L, result.totalAmount)
        assertEquals("•••• 4756", result.sourceAccountNumberMasked)
    }

    @Test
    fun `given confirm sample then maps the receipt and saved recipient`() {
        val result = requireNotNull(
            AppJson.decodeFromString<BaseResponse<VirtualAccountConfirmResponse>>(TRANSACTION_SAMPLE)
                .result?.toDomain(requestedId = "CHK-1")
        )

        assertEquals("TRX-VA-202612080930120001", result.detail.transactionId)
        assertEquals(352_500L, result.detail.totalAmount)
        assertTrue(result.saveRecipient.saved)
        assertEquals("SAV-883920", result.saveRecipient.savedRecipientId)
        assertEquals("", result.saveRecipient.reason)
    }

    @Test
    fun `given detail sample then maps the transaction without a failure`() {
        val result = requireNotNull(
            AppJson.decodeFromString<BaseResponse<VirtualAccountTransactionDetailResponse>>(TRANSACTION_SAMPLE)
                .result?.toDomain(requestedId = "TRX-1")
        )

        assertEquals("BSB26120800091827", result.referenceNumber)
        assertEquals("SUCCESS", result.transactionStatus)
        assertEquals("Tabungan Pesirah", result.sourceAccountName)
        assertEquals("905328000123456", result.vaNumber)
        assertEquals(350_000L, result.billAmount)
        assertEquals("1902261208000123", result.additionalInfo.single().value)
        assertEquals("", result.failureMessage)
    }

    @Test
    fun `given saved list sample without logoUrl then maps the items`() {
        val result = AppJson.decodeFromString<BaseResponse<VirtualAccountSavedListResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{"items":[
              {"savedRecipientId":"SAV-883921","alias":"UKT UNSRI Siti","serviceCode":"VA_UNSRI_UKT","serviceName":"Universitas Sriwijaya",
               "categoryId":"CAT_PENDIDIKAN","categoryName":"Pendidikan","fullVaNumber":"120010902118220","prefixCode":"12001",
               "subscriberNumber":"0902118220","customerName":"SITI RAHMAWATI","billerReference":"BILL-UNSRI-202612-1042",
               "vaFormat":{"prefixCode":"12001","fullNumberLengths":[15],"subscriberNumberMinLength":10,"subscriberNumberMaxLength":10,
                 "stripPrefixOnceOnly":true,"inputHint":"Masukkan 10 digit NIM/nomor tagihan"}}
            ],"totalSaved":1,"maxSavedLimit":20}}
            """
        ).result?.items.orEmpty().mapNotNull { it.toDomain() }.single()

        assertEquals("UKT UNSRI Siti", result.alias)
        assertEquals("120010902118220", result.vaNumber)
        assertEquals(10, result.format.subscriberNumberMaxLength)
        assertEquals("", result.logoUrl)
    }

    @Test
    fun `given edit sample without vaFormat then maps the item`() {
        val result = AppJson.decodeFromString<BaseResponse<VirtualAccountSavedItemResponse>>(
            """
            {"success":true,"code":"OK","message":"Success","data":{
              "savedRecipientId":"SAV-883920","alias":"Pajak Rumah Belitung","serviceCode":"VA_PAJAK_BELITUNG",
              "serviceName":"Pajak Daerah Belitung","categoryId":"CAT_PAJAK_DAERAH","categoryName":"Pajak Daerah",
              "fullVaNumber":"905328000123456","prefixCode":"90532","subscriberNumber":"8000123456",
              "customerName":"BUDI SANTOSO","billerReference":"BILL-BLT-202612-8821"}}
            """
        ).result?.toDomain()

        assertEquals("SAV-883920", result?.savedRecipientId)
        assertEquals("Pajak Rumah Belitung", result?.alias)
    }

    @Test
    fun `given delete sample with empty data then it parses`() {
        val response = AppJson.decodeFromString<BaseResponse<DeleteVirtualAccountSavedResponse>>(
            """{"success":true,"code":"OK","message":"Success","data":{}}"""
        )

        assertEquals(true, response.success)
    }

    private companion object {
        // Confirm and detail return the same payload
        val TRANSACTION_SAMPLE = """
            {"success":true,"code":"OK","message":"Success","data":{
              "transactionId":"TRX-VA-202612080930120001","idempotencyKey":"b2e4d890-4a12-4c91-a31e-7a991c0d1122",
              "referenceNumber":"BSB26120800091827","transactionStatus":"SUCCESS","transactionTime":"2026-12-08T02:30:12Z",
              "sourceAccount":{"accountId":"ACC-1029384756","accountName":"Tabungan Pesirah","accountNumberMasked":"•••• 4756"},
              "recipient":{"serviceCode":"VA_PAJAK_BELITUNG","serviceName":"Pajak Daerah Belitung","categoryName":"Pajak Daerah",
                "fullVaNumber":"905328000123456","customerName":"BUDI SANTOSO",
                "vaFormat":{"prefixCode":"90532","fullNumberLengths":[15],"stripPrefixOnceOnly":true}},
              "amounts":{"currency":"IDR","billAmount":"350000.00","adminFee":"2500.00","totalAmount":"352500.00"},
              "additionalInfo":[{"label":"NTPD","value":"1902261208000123"}],
              "saveRecipientResult":{"requested":true,"saved":true,"savedRecipientId":"SAV-883920","alias":"Pajak Rumah Belitung","reason":null},
              "failure":null}}
        """
    }
}

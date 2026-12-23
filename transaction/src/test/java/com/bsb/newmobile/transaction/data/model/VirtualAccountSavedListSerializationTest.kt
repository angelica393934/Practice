package com.bsb.newmobile.transaction.data.model

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.core.utils.AppJson
import com.bsb.newmobile.transaction.data.mapper.toDomain
import com.bsb.newmobile.transaction.data.model.request.DeleteVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.EditVirtualAccountSavedRequest
import com.bsb.newmobile.transaction.data.model.request.GetVirtualAccountSavedListRequest
import com.bsb.newmobile.transaction.data.model.response.DeleteVirtualAccountSavedResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedItemResponse
import com.bsb.newmobile.transaction.data.model.response.VirtualAccountSavedListResponse
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VirtualAccountSavedListSerializationTest {

    @Test
    fun `when GetVirtualAccountSavedListRequest has default empty keyword then AppJson still encodes keyword`() {
        val request = GetVirtualAccountSavedListRequest(skip = 0, limit = 50)

        val encoded = AppJson.encodeToString(request)
        val jsonObject = AppJson.decodeFromString<JsonObject>(encoded)

        assertEquals(0, jsonObject["skip"]?.jsonPrimitive?.int)
        assertEquals(50, jsonObject["limit"]?.jsonPrimitive?.int)
        assertTrue(jsonObject.containsKey("keyword"))
        assertEquals("", jsonObject["keyword"]?.jsonPrimitive?.content)
    }

    @Test
    fun `when saved list API response json is decoded then items, totals, and vaFormat map cleanly`() {
        val rawJson = """
            {
              "success": true,
              "code": "OK",
              "message": "Success",
              "data": {
                "items": [
                  {
                    "savedRecipientId": "SAV-883920",
                    "alias": "Pajak Rumah Belitung",
                    "serviceCode": "VA_PAJAK_BELITUNG",
                    "serviceName": "Pajak Daerah Belitung",
                    "categoryId": "CAT_PAJAK_DAERAH",
                    "categoryName": "Pajak Daerah",
                    "fullVaNumber": "905328000123456",
                    "prefixCode": "90532",
                    "subscriberNumber": "8000123456",
                    "customerName": "BUDI SANTOSO",
                    "billerReference": "BILL-BLT-202612-8821",
                    "vaFormat": {
                      "prefixCode": "90532",
                      "fullNumberLengths": [15],
                      "subscriberNumberMinLength": 10,
                      "subscriberNumberMaxLength": 10,
                      "stripPrefixOnceOnly": true,
                      "inputHint": "Masukkan 10 digit nomor pelanggan"
                    }
                  },
                  {
                    "savedRecipientId": "SAV-883921",
                    "alias": "UKT UNSRI Siti",
                    "serviceCode": "VA_UNSRI_UKT",
                    "serviceName": "Universitas Sriwijaya",
                    "categoryId": "CAT_PENDIDIKAN",
                    "categoryName": "Pendidikan",
                    "fullVaNumber": "120010902118220",
                    "prefixCode": "12001",
                    "subscriberNumber": "0902118220",
                    "customerName": "SITI RAHMAWATI",
                    "billerReference": "BILL-UNSRI-202612-1042",
                    "vaFormat": {
                      "prefixCode": "12001",
                      "fullNumberLengths": [15],
                      "subscriberNumberMinLength": 10,
                      "subscriberNumberMaxLength": 10,
                      "stripPrefixOnceOnly": true,
                      "inputHint": "Masukkan 10 digit NIM/nomor tagihan"
                    }
                  }
                ],
                "totalSaved": 2,
                "maxSavedLimit": 20
              }
            }
        """.trimIndent()

        val response = AppJson.decodeFromString<BaseResponse<VirtualAccountSavedListResponse>>(rawJson)

        assertEquals(true, response.success)
        assertEquals("OK", response.code)
        val data = response.result
        assertNotNull(data)
        assertEquals(2, data?.totalSaved)
        assertEquals(20, data?.maxSavedLimit)

        val domainItems = data?.items.orEmpty().mapNotNull { it.toDomain() }
        assertEquals(2, domainItems.size)
        assertEquals("SAV-883920", domainItems[0].savedRecipientId)
        assertEquals("Pajak Rumah Belitung", domainItems[0].alias)
        assertEquals("905328000123456", domainItems[0].vaNumber)
        assertEquals(listOf(15), domainItems[0].format.fullNumberLengths)
        assertEquals("SAV-883921", domainItems[1].savedRecipientId)
        assertEquals("UKT UNSRI Siti", domainItems[1].alias)
        assertEquals("Universitas Sriwijaya", domainItems[1].serviceName)
        assertEquals("Masukkan 10 digit NIM/nomor tagihan", domainItems[1].format.inputHint)
    }

    @Test
    fun `when EditVirtualAccountSavedRequest is encoded then AppJson contains savedRecipientId and alias`() {
        val request = EditVirtualAccountSavedRequest(
            savedRecipientId = "SAV-883920",
            alias = "Pajak Rumah Belitung",
        )

        val encoded = AppJson.encodeToString(request)
        val jsonObject = AppJson.decodeFromString<JsonObject>(encoded)

        assertEquals("SAV-883920", jsonObject["savedRecipientId"]?.jsonPrimitive?.content)
        assertEquals("Pajak Rumah Belitung", jsonObject["alias"]?.jsonPrimitive?.content)
    }

    @Test
    fun `when edit saved API response json without vaFormat is decoded then item maps cleanly`() {
        val rawJson = """
            {
              "success": true,
              "code": "OK",
              "message": "Success",
              "data": {
                "savedRecipientId": "SAV-883920",
                "alias": "Pajak Rumah Belitung",
                "serviceCode": "VA_PAJAK_BELITUNG",
                "serviceName": "Pajak Daerah Belitung",
                "categoryId": "CAT_PAJAK_DAERAH",
                "categoryName": "Pajak Daerah",
                "fullVaNumber": "905328000123456",
                "prefixCode": "90532",
                "subscriberNumber": "8000123456",
                "customerName": "BUDI SANTOSO",
                "billerReference": "BILL-BLT-202612-8821"
              }
            }
        """.trimIndent()

        val response = AppJson.decodeFromString<BaseResponse<VirtualAccountSavedItemResponse>>(rawJson)

        assertEquals(true, response.success)
        assertEquals("OK", response.code)
        val item = response.result?.toDomain()
        assertNotNull(item)
        assertEquals("SAV-883920", item?.savedRecipientId)
        assertEquals("Pajak Rumah Belitung", item?.alias)
        assertEquals("VA_PAJAK_BELITUNG", item?.serviceCode)
        assertEquals("905328000123456", item?.vaNumber)
        assertEquals("BUDI SANTOSO", item?.customerName)
        assertEquals("BILL-BLT-202612-8821", item?.billerReference)
    }

    @Test
    fun `when DeleteVirtualAccountSavedRequest is encoded then AppJson contains savedRecipientId`() {
        val request = DeleteVirtualAccountSavedRequest(savedRecipientId = "SAV-883920")

        val encoded = AppJson.encodeToString(request)
        val jsonObject = AppJson.decodeFromString<JsonObject>(encoded)

        assertEquals("SAV-883920", jsonObject["savedRecipientId"]?.jsonPrimitive?.content)
    }

    @Test
    fun `when delete saved API response json with empty data object is decoded then succeeds`() {
        val rawJson = """
            {
              "success": true,
              "code": "OK",
              "message": "Success",
              "data": {}
            }
        """.trimIndent()

        val response = AppJson.decodeFromString<BaseResponse<DeleteVirtualAccountSavedResponse>>(rawJson)

        assertEquals(true, response.success)
        assertEquals("OK", response.code)
        assertEquals("Success", response.message)
        assertNotNull(response.result)
    }
}

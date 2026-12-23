package com.bsb.newmobile.dashboard.presentation.notification.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationItemRowTest {

    private val amountColor = Color(0xFF16A34A)

    @Test
    fun `transaction body highlights rupiah amount with bold green and superscript cents`() {
        val result = formatNotificationBody(
            body = "Pembayaran sebesar Rp252.500 berhasil dari rekening utama.",
            category = NotificationCategory.TRANSACTION,
            amountColor = amountColor,
        )

        assertEquals(
            "Pembayaran sebesar Rp252,50000 berhasil dari rekening utama.",
            result.text,
        )
        assertTrue(
            result.spanStyles.any {
                it.item.color == amountColor && it.item.fontWeight == FontWeight.Bold
            },
        )
        assertTrue(
            result.spanStyles.any {
                it.item.color == amountColor && it.item.baselineShift == BaselineShift.Superscript
            },
        )
    }

    @Test
    fun `transaction body without amount returns plain text without spans`() {
        val body = "Transfer gagal karena saldo tidak cukup. Lihat resi untuk informasi selengkapnya."
        val result = formatNotificationBody(
            body = body,
            category = NotificationCategory.TRANSACTION,
            amountColor = amountColor,
        )

        assertEquals(body, result.text)
        assertTrue(result.spanStyles.isEmpty())
    }

    @Test
    fun `promo body with rupiah amount stays plain without highlight spans`() {
        val body = "Top up min. Rp50.000, cashback maks. Rp20.000. Berlaku hingga 31 Agustus 2026."
        val result = formatNotificationBody(
            body = body,
            category = NotificationCategory.PROMO,
            amountColor = amountColor,
        )

        assertEquals(body, result.text)
        assertTrue(result.spanStyles.isEmpty())
    }

    @Test
    fun `info body stays plain without highlight spans`() {
        val body = "Transfer sementara tidak tersedia 30 Agustus 2026, pukul 01.00–03.00 WIB."
        val result = formatNotificationBody(
            body = body,
            category = NotificationCategory.INFO,
            amountColor = amountColor,
        )

        assertEquals(body, result.text)
        assertTrue(result.spanStyles.isEmpty())
    }
}

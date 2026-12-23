package com.bsb.newmobile.dashboard.presentation.notification

import com.bsb.newmobile.coreui.theme.SysIcon
import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationMapperTest {

    @Test
    fun `outgoing transaction notifications use circleArrowUpRight icon`() {
        assertEquals(
            SysIcon.circleArrowUpRight,
            notificationIcon(NotificationCategory.TRANSACTION, "Pembayaran VA Berhasil"),
        )
        assertEquals(
            SysIcon.circleArrowUpRight,
            notificationIcon(NotificationCategory.TRANSACTION, "Transfer Antar Bank Berhasil"),
        )
        assertEquals(
            SysIcon.circleArrowUpRight,
            notificationIcon(NotificationCategory.TRANSACTION, "Transfer Terjadwal Gagal"),
        )
    }

    @Test
    fun `top up transaction notifications use wallet icon`() {
        assertEquals(
            SysIcon.wallet,
            notificationIcon(NotificationCategory.TRANSACTION, "Top Up DANA Berhasil"),
        )
        assertEquals(
            SysIcon.wallet,
            notificationIcon(NotificationCategory.TRANSACTION, "Top Up GoPay Berhasil"),
        )
    }

    @Test
    fun `incoming transfer notifications use circleArrowDownLeft icon`() {
        assertEquals(
            SysIcon.circleArrowDownLeft,
            notificationIcon(NotificationCategory.TRANSACTION, "Transfer Masuk"),
        )
    }

    @Test
    fun `promo notifications use discount icon`() {
        assertEquals(
            SysIcon.discount,
            notificationIcon(NotificationCategory.PROMO, "Cashback 20% Top Up GoPay"),
        )
    }

    @Test
    fun `info notifications use infoCircle icon`() {
        assertEquals(
            SysIcon.infoCircle,
            notificationIcon(NotificationCategory.INFO, "Jadwal Pemeliharaan Sistem"),
        )
    }

    @Test
    fun `toRowUi maps icon resource according to category and title`() {
        val item = NotificationItem(
            id = "n-1",
            category = NotificationCategory.TRANSACTION.apiValue,
            title = "Top Up GoPay Berhasil",
            body = "Top up GoPay sebesar Rp100.000 berhasil.",
            isRead = false,
            createdAt = "2026-08-29",
            reference = "REF-1",
            action = null,
        )

        val rowUi = item.toRowUi(NotificationCategory.TRANSACTION)

        assertEquals(SysIcon.wallet, rowUi.iconRes)
    }
}

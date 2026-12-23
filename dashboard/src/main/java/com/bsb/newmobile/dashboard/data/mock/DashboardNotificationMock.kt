package com.bsb.newmobile.dashboard.data.mock

import com.bsb.newmobile.dashboard.domain.model.NotificationCategory
import com.bsb.newmobile.dashboard.domain.model.NotificationItem
import java.time.LocalDate

// TODO(unconfirmed): fake data until the notification APIs are confirmed (U1, U4). Delete this file then.
internal object DashboardNotificationMock {

    // TODO(unconfirmed): no API for the Pesan unread count yet (U1). 0 while transaction history
    //  has no read flag, so the badge matches the all-read list
    const val MESSAGE_UNREAD_COUNT = 0

    private val transactionTemplates = listOf(
        "Pembayaran VA Berhasil" to "Pembayaran sebesar Rp252.500 dari rekening utama berhasil.",
        "Top Up GoPay Berhasil" to "Transaksi Top up sebesar Rp100.000 telah berhasil.",
        "Transfer Antar Bank Berhasil" to "Pengiriman Rp1.000.000 ke rekening bank lain berhasil.",
        "Transfer Masuk" to "Kamu menerima Rp1.000.000 dari YAH** HUS*** ke rekening ***2490.",
        "Transfer Antar Bank BSB" to "Transaksi transfer sesama sebesar Rp1.000.000 berhasil.",
    )
    private val promoTemplates = listOf(
        "Belanja Makin Hemat" to "Dapatkan diskon hingga Rp100.000 dengan BSB Mobile.",
        "Undian Super Grand Prize" to "Perbanyak transaksi dan menangkan hadiah menarik.",
    )
    private val infoTemplates = listOf(
        "Pemeliharaan Sistem" to "Layanan akan mengalami pemeliharaan terjadwal.",
        "Jaga Keamanan Akun" to "Jangan bagikan PIN dan OTP kepada siapa pun.",
    )

    fun notifications(category: NotificationCategory): List<NotificationItem> {
        val (templates, count) = when (category) {
            NotificationCategory.TRANSACTION -> transactionTemplates to 25
            NotificationCategory.PROMO -> promoTemplates to 12
            NotificationCategory.INFO -> infoTemplates to 12
        }
        val today = LocalDate.now()
        val perDay = (count + 2) / 3
        return List(count) { index ->
            val (title, body) = templates[index % templates.size]
            val id = "mock-${category.apiValue.lowercase()}-$index"
            NotificationItem(
                id = id,
                category = category.apiValue,
                title = title,
                body = body,
                isRead = index % 3 == 1,
                createdAt = today.minusDays((index / perDay).toLong()).toString(),
                reference = if (category == NotificationCategory.TRANSACTION) "BSB2025082000${4200 + index}" else null,
                action = null,
            )
        }
    }
}

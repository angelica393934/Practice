package com.bsb.newmobile.transfer.presentation.ack

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.screen.ack.AckScreen
import com.bsb.newmobile.coreui.screen.ack.AckState
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.transfer.domain.model.TransferAccountParty
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.presentation.detail.ScheduledFrequency

// Previews run the real mapper, so they show the transfer ACK with its own strings

private val previewReceipt = TransferReceipt(
    reference = "BSB20250820004202",
    status = "SUCCESS",
    statusLabel = "Berhasil",
    transactedAt = "2025-08-20T04:20:00+07:00",
    transferType = "BSB",
    serviceLabel = "Transfer Sesama",
    source = TransferAccountParty(accountNumber = "1930912345677", ownerName = "Robet Davis Chaniago"),
    destination = TransferAccountParty(
        name = "Muhammad Yahya",
        bankName = "Bank Sumsel Babel",
        accountNumber = "1988877999",
    ),
    amount = 500_000L,
    fee = 0L,
    total = 500_000L,
)

@Preview(name = "Transfer success", showBackground = true, heightDp = 1000)
@Composable
private fun TransferAckSuccessPreview() {
    TransferAckPreview(previewReceipt.copy(note = "Bayar kos Desember"))
}

@Preview(name = "Transfer failed", showBackground = true, heightDp = 1000)
@Composable
private fun TransferAckFailedPreview() {
    TransferAckPreview(
        previewReceipt.copy(
            status = "FAILED",
            failureReason = "Transaksi tidak dapat diproses demi keamanan rekening Anda. " +
                "Hubungi Call Center untuk informasi lebih lanjut.",
        )
    )
}

@Preview(name = "Transfer pending", showBackground = true, heightDp = 1000)
@Composable
private fun TransferAckPendingPreview() {
    TransferAckPreview(previewReceipt.copy(status = "PENDING", fee = 2_500L, total = 502_500L))
}

@Preview(name = "Scheduled transfer, monthly", showBackground = true, heightDp = 1400)
@Composable
private fun TransferAckScheduledMonthlyPreview() {
    TransferAckPreview(
        previewReceipt.copy(
            isScheduled = true,
            scheduledFrequency = ScheduledFrequency.MONTHLY,
            scheduledDayOfMonth = 25,
            scheduledDateText = "Kamis, 25 Desember 2026",
            scheduledRangeText = "Des 2026 - Mei 2027",
            scheduledNextDateText = "25 Desember 2026",
            note = "Bayar kos",
        )
    )
}

@Preview(name = "Scheduled transfer, once", showBackground = true, heightDp = 1300)
@Composable
private fun TransferAckScheduledOncePreview() {
    TransferAckPreview(
        previewReceipt.copy(
            isScheduled = true,
            scheduledFrequency = ScheduledFrequency.ONCE,
            scheduledDateText = "Kamis, 25 Desember 2026",
        )
    )
}

@Composable
private fun TransferAckPreview(receipt: TransferReceipt) {
    val ackReceipt = receipt.toAckReceipt()
    BsbTheme {
        AckScreen(
            state = AckState(id = ackReceipt.id, receipt = ackReceipt),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

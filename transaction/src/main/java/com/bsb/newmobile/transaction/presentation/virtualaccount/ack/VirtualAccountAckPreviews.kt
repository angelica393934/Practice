package com.bsb.newmobile.transaction.presentation.virtualaccount.ack

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.coreui.screen.ack.AckScreen
import com.bsb.newmobile.coreui.screen.ack.AckState
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.transaction.domain.model.VirtualAccountAdditionalInfo
import com.bsb.newmobile.transaction.domain.model.VirtualAccountTransactionDetail

// Previews run the real mapper on the backend proposal's sample, so they show the VA ACK with its own strings

private val previewDetail = VirtualAccountTransactionDetail(
    transactionId = "TRX-VA-202612080930120001",
    referenceNumber = "BSB26120800091827",
    transactionStatus = "SUCCESS",
    transactionTime = "2026-12-08T02:30:12Z",
    sourceAccountName = "Robet Davis Chaniago",
    sourceAccountNumberMasked = "19309****77",
    serviceName = "Pajak Daerah Belitung",
    categoryName = "Pajak Daerah",
    vaNumber = "905328000123456",
    customerName = "BUDI SANTOSO",
    billAmount = 250_000,
    adminFee = 2_500,
    totalAmount = 252_500,
    currency = "IDR",
    additionalInfo = listOf(
        VirtualAccountAdditionalInfo("Jenis Pajak", "PBB-P2"),
        VirtualAccountAdditionalInfo("Masa Pajak", "2026"),
        VirtualAccountAdditionalInfo("NTPD", "190226120800012"),
    ),
    failureMessage = "",
)

@Preview(name = "VA success", showBackground = true, heightDp = 1100)
@Composable
private fun VirtualAccountAckSuccessPreview() {
    VirtualAccountAckPreview(previewDetail)
}

@Preview(name = "VA failed", showBackground = true, heightDp = 1100)
@Composable
private fun VirtualAccountAckFailedPreview() {
    VirtualAccountAckPreview(
        previewDetail.copy(
            transactionStatus = "FAILED",
            failureMessage = "Pembayaran Virtual Account gagal. Cek riwayat transaksi sebelum mencoba lagi.",
        )
    )
}

@Preview(name = "VA pending", showBackground = true, heightDp = 1100)
@Composable
private fun VirtualAccountAckPendingPreview() {
    VirtualAccountAckPreview(previewDetail.copy(transactionStatus = "PENDING"))
}

@Preview(name = "VA without additional info, no admin fee", showBackground = true, heightDp = 1000)
@Composable
private fun VirtualAccountAckNoAdditionalInfoPreview() {
    VirtualAccountAckPreview(
        previewDetail.copy(adminFee = 0, totalAmount = 250_000, additionalInfo = emptyList())
    )
}

@Composable
private fun VirtualAccountAckPreview(detail: VirtualAccountTransactionDetail) {
    val ackReceipt = detail.toAckReceipt()
    BsbTheme {
        AckScreen(
            state = AckState(id = ackReceipt.id, receipt = ackReceipt),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

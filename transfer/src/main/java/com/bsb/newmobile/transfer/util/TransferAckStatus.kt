package com.bsb.newmobile.transfer.util

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bsb.newmobile.coreui.R as CoreUiR
import com.bsb.newmobile.transfer.R

enum class TransferAckStatus(
    @StringRes val titleRes: Int,
    @DrawableRes val illustrationRes: Int,
    val defaultTitle: String,
) {
    SUCCESS(
        titleRes = R.string.title_transaction_success,
        illustrationRes = CoreUiR.drawable.ic_ack_success,
        defaultTitle = "Transaksi Berhasil",
    ),
    FAILED(
        titleRes = R.string.title_transaction_failed,
        illustrationRes = CoreUiR.drawable.ic_ack_failed,
        defaultTitle = "Transaksi Gagal",
    ),
    PENDING(
        titleRes = R.string.title_transaction_in_process,
        illustrationRes = CoreUiR.drawable.ic_ack_pending,
        defaultTitle = "Transaksi Dalam Proses",
    );

    companion object {
        fun from(status: String?): TransferAckStatus = when (status?.trim()?.uppercase()) {
            "FAILED", "GAGAL" -> FAILED
            "PENDING", "IN_PROCESS", "IN_PROGRESS", "DI_PROSES", "PROSES", "BELUM_PASTI" -> PENDING
            else -> SUCCESS
        }
    }
}

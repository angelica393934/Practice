package com.bsb.newmobile.coreui.screen.ack

import androidx.annotation.DrawableRes
import com.bsb.newmobile.coreui.R

enum class AckStatus(@param:DrawableRes val iconRes: Int) {
    SUCCESS(R.drawable.ic_ack_success),
    FAILED(R.drawable.ic_ack_failed),
    PENDING(R.drawable.ic_ack_pending);

    companion object {
        /** Anything that is not clearly failed or pending is treated as success. */
        fun from(status: String?): AckStatus = when (status?.trim()?.uppercase()) {
            "FAILED", "GAGAL" -> FAILED
            "PENDING", "IN_PROCESS", "IN_PROGRESS", "DI_PROSES", "PROSES", "BELUM_PASTI" -> PENDING
            else -> SUCCESS
        }
    }
}

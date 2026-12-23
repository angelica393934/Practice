package com.bsb.newmobile.dashboard.domain.model

// TODO(unconfirmed): category filter values sent to the API are assumed (U3)
enum class NotificationCategory(val apiValue: String) {
    TRANSACTION("TRANSACTION"),
    PROMO("PROMO"),
    INFO("INFO"),
}

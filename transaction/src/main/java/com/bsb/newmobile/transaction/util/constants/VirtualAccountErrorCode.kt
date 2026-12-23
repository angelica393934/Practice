package com.bsb.newmobile.transaction.util.constants

object VirtualAccountErrorCode {
    // TODO(va-list-api): confirm the error code the backend returns for a VA number with non-digits
    const val INVALID_VA_NUMBER = "INVALID_VA_NUMBER"
    const val VA_NOT_FOUND = "VA_NOT_FOUND"
    const val BILL_EXPIRED = "BILL_EXPIRED"
    const val BILL_PAID = "BILL_PAID"
    const val BILL_STATUS_EXPIRED = "EXPIRED"
    const val BILL_STATUS_PAID = "PAID"
}

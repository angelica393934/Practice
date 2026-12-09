package com.bsb.newmobile.transfer.util.constants

object TransferErrorCode {
    const val SUFFIX_ERROR_TRANSFER = "E_TRF"
}

val String?.isTransferError: Boolean
    get() = this?.contains(TransferErrorCode.SUFFIX_ERROR_TRANSFER, ignoreCase = true) == true
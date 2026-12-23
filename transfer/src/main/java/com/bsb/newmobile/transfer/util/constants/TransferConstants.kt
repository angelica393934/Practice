package com.bsb.newmobile.transfer.util.constants

object TransferConstants {
    const val BSB_BANK_CODE = "120"
    const val BSB_BANK_NAME = "Bank Sumsel Babel"

    /** Shows the scheduled transfer cards on the transfer and transfer detail screens. */
    const val IS_SCHEDULED_TRANSFER_ENABLED = false

    /** Same-bank covers BSB recipients and the user's own accounts; anything else is interbank. */
    fun isSameBank(bankCode: String?): Boolean =
        bankCode.isNullOrBlank() ||
            bankCode.equals(BSB_BANK_CODE, ignoreCase = true) ||
            bankCode.equals("BSB", ignoreCase = true) ||
            bankCode.equals("OWN_ACCOUNT", ignoreCase = true)
}
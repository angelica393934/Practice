package com.bsb.newmobile.transaction.domain.model

/** The result of one VA payment confirmation, shown on the VA ACK. */
data class VirtualAccountConfirmReceipt(
    val detail: VirtualAccountTransactionDetail,
    val saveRecipient: VirtualAccountSavedRecipient,
)

/** The outcome of the "save this VA number" choice sent with the confirmation. */
data class VirtualAccountSavedRecipient(
    val requested: Boolean,
    val saved: Boolean,
    /** Empty when the VA number was not saved. */
    val savedRecipientId: String,
    /** Empty when the VA number was not saved. */
    val alias: String,
    /** Why the VA number could not be saved, empty when it was saved or not requested. */
    val reason: String,
)

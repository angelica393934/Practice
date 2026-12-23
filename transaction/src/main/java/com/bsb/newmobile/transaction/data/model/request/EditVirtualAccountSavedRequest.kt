package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EditVirtualAccountSavedRequest(
    @SerialName("savedRecipientId")
    val savedRecipientId: String,
    @SerialName("alias")
    val alias: String,
)

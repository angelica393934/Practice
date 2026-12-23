package com.bsb.newmobile.transaction.data.model.request

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class GetVirtualAccountSavedListRequest(
    @SerialName("skip")
    val skip: Int,
    @SerialName("limit")
    val limit: Int,
    @SerialName("keyword")
    @EncodeDefault(EncodeDefault.Mode.ALWAYS)
    val keyword: String = "",
)

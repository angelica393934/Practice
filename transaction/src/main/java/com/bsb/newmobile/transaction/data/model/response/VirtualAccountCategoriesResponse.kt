package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VirtualAccountCategoriesResponse(
    @SerialName("categories")
    val categories: List<VirtualAccountCategoryResponse>? = null,
)

@Serializable
data class VirtualAccountCategoryResponse(
    @SerialName("categoryId")
    val categoryId: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("iconUrl")
    val iconUrl: String? = null,
    @SerialName("displayOrder")
    val displayOrder: Int? = null,
    @SerialName("isActive")
    val isActive: Boolean? = null,
)

package com.bsb.newmobile.core.semantics

import androidx.annotation.Keep

@Keep
data class SemanticsMetaData(
    val testTag: String,
    val contentDescription: String? = null,
)

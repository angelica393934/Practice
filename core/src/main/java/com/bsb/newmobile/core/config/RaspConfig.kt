package com.bsb.newmobile.core.config

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Per-detector RASP switches from cfg_rasp, RASP itself is switched by flag_rasp.
 * A missing field keeps the current protection, so a partial config never turns a detector off.
 */
@Keep
@Serializable
data class RaspDetectorConfig(
    @SerialName("app_tampering")
    val appTampering: Boolean = false,
    val hook: Boolean = false,
    val malware: Boolean = false,
    val root: Boolean = true,
    val cloner: Boolean = false,
    val emulator: Boolean = true,
    val debugger: Boolean = true,
    @SerialName("dev_setting")
    val devSetting: Boolean = false,
    val installer: Boolean = false,
    @SerialName("supported_alternative_stores")
    val supportedAlternativeStores: List<String> = listOf(
        "com.android.vending",
        "com.google.android.feedback",
    ),
)

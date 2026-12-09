package com.bsb.newmobile.core.config

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class ForceUpdateConfig(
    @SerialName("require_force_update")
    val requireForceUpdate: Boolean = false,
    @SerialName("version_code")
    val versionCode: Int = 0,
)

@Keep
@Serializable
data class MaintenanceModeConfig(
    @SerialName("require_maintenance_mode")
    val requireMaintenanceMode: Boolean = false,
    @SerialName("maintenance_message")
    val maintenanceMessage: String = "",
)

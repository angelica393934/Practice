package com.bsb.newmobile.security

import androidx.annotation.StringRes
import com.bsb.newmobile.R
import com.nbs.nucleo_security.RaspErrorType

/** RASP threats the app blocks on, each with the message shown in the security sheet. */
enum class SecurityThreat(@StringRes val message: Int) {
    INSTALLER(R.string.message_app_security_play_store),
    ROOTED(R.string.message_app_security_rooted),
    CLONER(R.string.message_app_security_cloner),
    DEBUGGER(R.string.message_app_security_debugger),
    DEV_SETTING(R.string.message_app_security_dev_setting),
    EMULATOR(R.string.message_app_security_emulator),
    APP_TAMPERING(R.string.label_default_security_detected),
    HOOK(R.string.label_default_security_detected),
    MALWARE(R.string.label_default_security_detected),

    // InitializationFailed and the detectors we don't enable
    UNKNOWN(R.string.label_default_security_detected),
    ;

    companion object {
        fun from(type: RaspErrorType): SecurityThreat = when (type) {
            RaspErrorType.InstallerNotValid -> INSTALLER
            RaspErrorType.RootDetected -> ROOTED
            RaspErrorType.ClonnerDetected -> CLONER
            RaspErrorType.DebuggerDetected -> DEBUGGER
            RaspErrorType.DevSettingEnabled -> DEV_SETTING
            RaspErrorType.EmulatorDetected -> EMULATOR
            RaspErrorType.AppTamperingDetected -> APP_TAMPERING
            RaspErrorType.HookDetected -> HOOK
            RaspErrorType.MalwareDetected -> MALWARE
            else -> UNKNOWN
        }
    }
}

package com.bsb.newmobile.corenetwork.model

import com.bsb.newmobile.core.exceptions.ApiException

enum class AuthErrorCode(val code: String, val defaultMessage: String) {
    INVALID_OTP("E_OTP_1", "Kode OTP tidak sesuai"),
    EXPIRED_OTP("E_OTP_2", "Kode OTP telah kedaluwarsa"),
    OTP_CANNOT_BE_SENT("E_OTP_3", "Kode belum dapat dikirim"),
    OTP_RATE_LIMITED("E_OTP_4", "Permintaan OTP dibatasi"),
    WEAK_PIN_PATTERN("E_PIN_3", "Pola PIN lemah"),
    CREDENTIALS_MISMATCH("E_AUTH_1", "ID Pengguna atau kata sandi tidak sesuai"),
    LOGIN_ATTEMPT_EXCEEDED("E_AUTH_2", "Batas percobaan masuk telah tercapai"),
    ACCOUNT_BLOCKED("E_AUTH_3", "Akun diblokir"),
    SESSION_EXPIRED("E_AUTH_4", "Sesi Anda telah berakhir"),
    INVALID_ACTIVATION_TOKEN("E_AUTH_5", "Activation token tidak valid"),
    DEVICE_NOT_ACTIVATED("E_AUTH_6", "Perangkat belum aktivasi"),
    PHONE_NOT_REGISTERED("E_AUTH_7", "Nomor HP tidak terdaftar"),
    USER_ID_TAKEN_OR_INVALID("E_AUTH_8", "User ID sudah dipakai atau format salah"),
    WEAK_PASSWORD("E_AUTH_9", "Kata sandi tidak memenuhi aturan"),
    INVALID_BIOMETRIC_SIGNATURE("E_AUTH_10", "Signature biometrik tidak valid atau kedaluwarsa"),
    INCORRECT_ACCESS_PIN("E_AUTH_11", "PIN akses salah"),
    ACCOUNT_NOT_OWNED("E_COMM_2", "Rekening bukan milik pengguna"),
    TRANSACTION_RANGE_EXCEEDED("E_TRX_1", "Rentang filter lebih dari 7 hari"),
    UNKNOWN("UNKNOWN", "Terjadi kesalahan pada sistem");

    companion object {
        fun fromCode(code: String?): AuthErrorCode {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: UNKNOWN
        }
    }
}

val ApiException.authErrorCode: AuthErrorCode
    get() = AuthErrorCode.fromCode(code)

// The login API reuses these codes with their own meaning, so only check them on login errors
val ApiException.isLoginPinNotActivated: Boolean
    get() = authErrorCode == AuthErrorCode.WEAK_PASSWORD

val ApiException.isBiometricNotActivated: Boolean
    get() = authErrorCode == AuthErrorCode.INVALID_BIOMETRIC_SIGNATURE

val Throwable.isLoginSecurityNotActivated: Boolean
    get() = this is ApiException && (isLoginPinNotActivated || isBiometricNotActivated)

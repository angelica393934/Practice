package com.bsb.newmobile.corenetwork.helper.ssl

interface DynamicSSLProvider {
    suspend fun ensureInitialized()

    /** Returns null when pinning is switched off or there are no pins. */
    fun getCertificatePinnerSync(): DynamicCertificatePinner?
}

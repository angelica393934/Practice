package com.bsb.newmobile.security

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bsb.newmobile.BuildConfig
import com.bsb.newmobile.core.config.NbsConfig
import com.bsb.newmobile.core.config.RaspDetectorConfig
import com.bsb.newmobile.core.config.key.ConfigKey
import com.bsb.newmobile.core.config.key.FlagKey
import com.nbs.nucleo_security.NucleoRasp
import com.nbs.nucleo_security.RaspConfig
import timber.log.Timber

/**
 * Starts nucleo-security (Talsec freeRASP). Threats are delivered to every started Activity
 * implementing FreeRaspListener, see MainActivity.
 */
object AppSecurity {

    /**
     * Needs NbsConfig initialized. RASP has to start before the first fetch finishes, so this reads
     * the config activated on an earlier launch, or the bundled defaults. A remote change applies
     * from the next cold start.
     */
    fun init(application: Application) {
        // Release only: detectors are off on debug anyway, and freeRASP's startup work alone
        // was enough to time out the first API calls on a Pixel 3a (Android 12)
        if (BuildConfig.BUILD_TYPE != "release") return
        // Protected unless the flag explicitly turns it off
        if (!NbsConfig.getFlagConfig(FlagKey.RASP, default = true).enabled) {
            Timber.tag("rasp").w("RASP disabled by remote config")
            return
        }
        val remoteConfig =
            NbsConfig.getObject<RaspDetectorConfig>(ConfigKey.RASP) ?: RaspDetectorConfig()

        NucleoRasp.Builder(
            application,
            ProcessLifecycleOwner.get().lifecycleScope,
            application.packageName,
        )
            .enableFreeRasp(
                enabled = true,
                config = RaspConfig(
                    // Flavor suffixes (.dev, .staging) are part of APPLICATION_ID
                    expectedPackageName = BuildConfig.APPLICATION_ID,
                    signingCertificateHashes = BuildConfig.RASP_CERT_HASHES
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() },
                    watcherEmail = BuildConfig.RASP_WATCHER_EMAIL,
                    supportedAlternativeStores = remoteConfig.supportedAlternativeStores,
                    isProduction = true,
                ),
            )
            .enableMalwareDetection(remoteConfig.malware)
            .enableAppTamperingDetection(remoteConfig.appTampering)
            .enableHookDetection(remoteConfig.hook)
            .enableRootDetection(remoteConfig.root)
            .enableClonerDetection(remoteConfig.cloner)
            .enableEmulatorDetection(remoteConfig.emulator)
            .enableDevSettingDetection(remoteConfig.devSetting)
            .enableDebuggerDetection(remoteConfig.debugger)
            .enableCheckInstaller(remoteConfig.installer)
            .start()
    }
}

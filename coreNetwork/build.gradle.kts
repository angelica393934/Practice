import com.android.build.api.variant.BuildConfigField
import config.VersionHandler
import utils.coreNetworkModuleDeps
import utils.envProperty
import utils.optionalEnvProperty

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.hilt)
    alias(libs.plugins.nbs.feature.network)
    alias(libs.plugins.nbs.feature.serialization)
    alias(libs.plugins.nbs.feature.unit.test)
    alias(libs.plugins.nbs.feature.android.test)
}

android {
    namespace = "com.bsb.newmobile.corenetwork"

    defaultConfig {
        buildConfigField("boolean", "USE_MOCK", VersionHandler.USE_MOCK.toString())
        buildConfigField(
            "boolean",
            "VIRTUAL_ACCOUNT_DEMO_MODE",
            VersionHandler.VIRTUAL_ACCOUNT_DEMO_MODE.toString(),
        )
    }
}

androidComponents {
    onVariants { variant ->
        val flavorKey = variant.flavorName.orEmpty().uppercase()
        fun stringField(value: String): BuildConfigField<String> {
            val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
            return BuildConfigField("String", "\"$escaped\"", null)
        }
        listOf("BASE_URL", "ANONYMOUS_USERNAME", "ANONYMOUS_PASSWORD").forEach { key ->
            variant.buildConfigFields?.put(key, envProperty("${key}_$flavorKey").map(::stringField))
        }
        // API Gateway /v3 payload encryption key. A flavor without one still builds, but its
        // /v3 calls fail until the key is filled in.
        listOf("V3_KEY_ID", "V3_PUBLIC_KEY").forEach { key ->
            variant.buildConfigFields?.put(key, optionalEnvProperty("${key}_$flavorKey").map(::stringField))
        }
        // true: API calls go to /v3 with encrypted payloads. false or blank: the endpoint's own
        // v1/v2 path with plain JSON.
        variant.buildConfigFields?.put(
            "PAYLOAD_ENCRYPTION_ENABLED",
            optionalEnvProperty("PAYLOAD_ENCRYPTION_ENABLED_$flavorKey").map { value ->
                BuildConfigField("boolean", value.equals("true", ignoreCase = true), null)
            },
        )
    }
}

dependencies {
    coreNetworkModuleDeps(project)
}
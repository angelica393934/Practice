import com.android.build.api.variant.BuildConfigField
import config.VersionHandler
import utils.coreNetworkModuleDeps
import utils.envProperty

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
    }
}

androidComponents {
    onVariants { variant ->
        val flavorKey = variant.flavorName.orEmpty().uppercase()
        listOf("BASE_URL", "ANONYMOUS_USERNAME", "ANONYMOUS_PASSWORD").forEach { key ->
            variant.buildConfigFields?.put(
                key,
                envProperty("${key}_$flavorKey").map { value ->
                    val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
                    BuildConfigField("String", "\"$escaped\"", null)
                },
            )
        }
    }
}

dependencies {
    coreNetworkModuleDeps(project)
}
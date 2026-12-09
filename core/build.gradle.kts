import com.android.build.api.variant.BuildConfigField
import utils.envProperty

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.compose)
    alias(libs.plugins.nbs.feature.hilt)
    alias(libs.plugins.nbs.feature.network)
    alias(libs.plugins.nbs.feature.database)
    alias(libs.plugins.nbs.feature.firebase)
    alias(libs.plugins.nbs.feature.serialization)
    alias(libs.plugins.nbs.feature.unit.test)
}

android {
    namespace = "com.bsb.newmobile.core"
}

androidComponents {
    onVariants { variant ->
        variant.buildConfigFields?.put(
            "DB_CIPHER_KEY",
            envProperty("DB_CIPHER_KEY").map { value ->
                val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
                BuildConfigField("String", "\"$escaped\"", null)
            },
        )
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    implementation(libs.bundles.lifecycle)
    implementation(libs.tink)
    implementation(libs.bundles.datastore)
    implementation(libs.accompanist.permissions)
    implementation(libs.bundles.paging)
    implementation(libs.workmanager)
    implementation(libs.bundles.barcode)
    implementation(libs.androidx.biometric)
    api(libs.bundles.coil)
    // Camera disabled until QRIS is implemented (see EktpCaptureAnalyzer.kt).
//    implementation(libs.bundles.camera)
    implementation(libs.play.services.location)
    implementation(libs.kotlin.reflect)
    androidTestImplementation(libs.workmanager.testing)
    testImplementation(kotlin("test"))
}
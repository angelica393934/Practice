import utils.authorizationModuleDeps

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.hilt)
    alias(libs.plugins.nbs.feature.compose)
    alias(libs.plugins.nbs.feature.firebase)
    alias(libs.plugins.nbs.feature.serialization)
    alias(libs.plugins.nbs.feature.network)
    alias(libs.plugins.nbs.feature.navigation)
    alias(libs.plugins.nbs.feature.unit.test)
    alias(libs.plugins.nbs.feature.android.test)
}

android {
    namespace = "com.bsb.newmobile.authorization"
}

dependencies {
    authorizationModuleDeps(project)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    api(libs.androidx.biometric)
    implementation(libs.androidx.datastore.preferences)
}

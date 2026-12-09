import utils.accountSummaryModuleDeps

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.hilt)
    alias(libs.plugins.nbs.feature.compose)
    alias(libs.plugins.nbs.feature.network)
    alias(libs.plugins.nbs.feature.firebase)
    alias(libs.plugins.nbs.feature.serialization)
    alias(libs.plugins.nbs.feature.navigation)
    alias(libs.plugins.nbs.feature.unit.test)
    alias(libs.plugins.nbs.feature.android.test)
}

android {
    namespace = "com.bsb.newmobile.accountsummary"
}

dependencies {
    accountSummaryModuleDeps(project)
    implementation(project(":coreNetwork"))
    implementation(project(":shared"))
    implementation(project(":transfer"))
    implementation(libs.bundles.paging)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}

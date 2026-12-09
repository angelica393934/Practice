import utils.sharedModuleDeps

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.hilt)
    alias(libs.plugins.nbs.feature.network)
    alias(libs.plugins.nbs.feature.serialization)
    alias(libs.plugins.nbs.feature.unit.test)
}

android {
    namespace = "com.bsb.newmobile.shared"
}

dependencies {
    sharedModuleDeps(project)
    implementation(libs.bundles.paging)
}

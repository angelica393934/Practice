import utils.coreUiModuleDeps

plugins {
    alias(libs.plugins.nbs.library)
    alias(libs.plugins.nbs.feature.compose)
    alias(libs.plugins.nbs.feature.unit.test)
}

android {
    namespace = "com.bsb.newmobile.coreui"
}

dependencies {
    coreUiModuleDeps(project)
    // The reusable ACK screen (screen/ack) has its own ViewModel
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}

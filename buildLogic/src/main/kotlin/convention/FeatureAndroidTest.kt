package convention

import org.gradle.api.Plugin
import org.gradle.api.Project
import utils.androidTestImplementation
import utils.androidTestImplementationBundle

class FeatureAndroidTest : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            androidTestImplementationBundle("android-testing")
            androidTestImplementation("androidx-junit-ktx")
        }
    }
}

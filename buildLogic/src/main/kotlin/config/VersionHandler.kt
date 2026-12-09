package config

import org.gradle.api.Project

object VersionHandler {
    /*** Versioning ***/
    private const val MAJOR_VERSION = 1
    private const val MINOR_VERSION = 0
    private const val PATCH_VERSION = 0
    private const val BUMP_VERSION = 31
    private const val VERSION_LABEL = ""
    const val USE_MOCK = false
    private const val MOCK_VERSION_LABEL = "mock"
    private const val MAJOR_VERSION_BUILD_NUMBER = 1000000
    private const val MINOR_VERSION_BUILD_NUMBER = 10000
    private const val PATCH_VERSION_BUILD_NUMBER = 100

    fun generateVersionCode(project: Project): Int = if (!project.hasProperty("APP_BUILD_NUMBER")) {
        (MAJOR_VERSION * MAJOR_VERSION_BUILD_NUMBER) +
                (MINOR_VERSION * MINOR_VERSION_BUILD_NUMBER) +
                (PATCH_VERSION * PATCH_VERSION_BUILD_NUMBER) +
                BUMP_VERSION
    } else {
        project.property("APP_BUILD_NUMBER").toString().toIntOrNull() ?: 1
    }

    // e.g. 1.0.0-devDebug, 1.0.0-stagingReleaseMock; production release keeps the bare version (plus label if set)
    fun generateVersionName(variantName: String, isProductionRelease: Boolean): String {
        val label = VERSION_LABEL.ifBlank { if (USE_MOCK) MOCK_VERSION_LABEL else "" }
        val suffix =
            if (isProductionRelease) label else variantName + label.replaceFirstChar { it.uppercase() }
        val versionName = "$MAJOR_VERSION.$MINOR_VERSION.$PATCH_VERSION"
        return if (suffix.isEmpty()) versionName else "$versionName-$suffix"
    }
}
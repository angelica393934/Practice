package config

enum class AppFlavor(
    val flavorName: String,
    val applicationIdSuffix: String?,
    val appNamePrefix: String?,
) {
    DEV("dev", ".dev", "Dev"),
    STAGING("staging", ".staging", "Staging"),
    PROD("prod", null, null),
    ;

    val appName: String
        get() = listOfNotNull(appNamePrefix, ProjectConfig.APP_NAME).joinToString(" ")

    companion object {
        const val DIMENSION = "environment"
    }
}

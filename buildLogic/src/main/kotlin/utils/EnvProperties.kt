package utils

import org.gradle.api.Project
import org.gradle.api.provider.Provider
import java.util.Properties

private const val ENV_FILE_NAME = "env.properties"

data class SigningCredentials(
    val storeFile: String,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

/**
 * Lazily reads [key] from the root env.properties file.
 * Fails only when the value is resolved, so a blank key doesn't break other flavors.
 */
fun Project.envProperty(key: String): Provider<String> {
    val envFile = envFileContent()
    return provider {
        val content = envFile.orNull
            ?: error("$ENV_FILE_NAME not found. Copy $ENV_FILE_NAME.example to $ENV_FILE_NAME and fill it in.")
        parseValue(content, key)
            ?: error("$key is missing or blank in $ENV_FILE_NAME. See $ENV_FILE_NAME.example.")
    }
}

/**
 * Reads the signing credentials for [flavorKey], such as DEV, and optional [buildTypeKey], such as RELEASE or DEBUG.
 * Signing configs need their values during configuration, so this can't be lazy.
 * Returns null when the whole set is blank, and fails when it's only partly filled in.
 */
fun Project.signingCredentials(
    flavorKey: String,
    buildTypeKey: String? = null
): SigningCredentials? {
    val content = envFileContent().orNull.orEmpty()

    val candidatePrefixes = buildList {
        if (buildTypeKey != null) {
            add("${flavorKey}_${buildTypeKey.uppercase()}")
        }
        add(flavorKey)
        if (buildTypeKey == null || !buildTypeKey.equals("RELEASE", ignoreCase = true)) {
            add("${flavorKey}_RELEASE")
        }
    }

    val selectedPrefix = candidatePrefixes.firstOrNull { prefix ->
        listOf("KEYSTORE_FILE", "KEYSTORE_PASSWORD", "KEY_ALIAS").any { key ->
            parseValue(content, "${key}_$prefix") != null
        }
    } ?: return null

    val storeFile = parseValue(content, "KEYSTORE_FILE_$selectedPrefix")
    val storePassword = parseValue(content, "KEYSTORE_PASSWORD_$selectedPrefix")
    val keyAlias = parseValue(content, "KEY_ALIAS_$selectedPrefix")
    val keyPassword = parseValue(content, "KEY_PASSWORD_$selectedPrefix") ?: storePassword

    val missing = mutableListOf<String>()
    if (storeFile == null) missing.add("KEYSTORE_FILE_$selectedPrefix")
    if (storePassword == null) missing.add("KEYSTORE_PASSWORD_$selectedPrefix")
    if (keyAlias == null) missing.add("KEY_ALIAS_$selectedPrefix")

    check(missing.isEmpty()) { "Incomplete signing config in $ENV_FILE_NAME, missing: $missing" }
    return SigningCredentials(storeFile!!, storePassword!!, keyAlias!!, keyPassword!!)
}

private fun Project.envFileContent(): Provider<String> =
    providers.fileContents(rootProject.layout.projectDirectory.file(ENV_FILE_NAME)).asText

private fun parseValue(content: String, key: String): String? =
    Properties().apply { load(content.reader()) }
        .getProperty(key)
        ?.trim()
        ?.takeIf { it.isNotEmpty() }


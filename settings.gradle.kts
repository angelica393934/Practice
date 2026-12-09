pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // NBS private Maven (nucleo-security). Credentials live in env.properties (or ~/.gradle/gradle.properties).
        val envFile = file("env.properties")
        val mavenProps = java.util.Properties().apply {
            if (envFile.exists()) {
                envFile.inputStream().use { load(it) }
            }
        }
        val mavenUrl = mavenProps.getProperty("mavenUrl") ?: providers.gradleProperty("mavenUrl")
            .getOrElse("https://invalid.localhost")
        val mavenUsername = mavenProps.getProperty("mavenUsername")
            ?: providers.gradleProperty("mavenUsername").orNull
        val mavenPassword = mavenProps.getProperty("mavenPassword")
            ?: providers.gradleProperty("mavenPassword").orNull

        maven {
            url = uri(mavenUrl)
            credentials {
                username = mavenUsername
                password = mavenPassword
            }
            content { includeGroup("com.nbsengineering") }
        }
        // Talsec freeRASP, pulled in transitively by nucleo-security
        maven {
            url = uri("https://europe-west3-maven.pkg.dev/talsec-artifact-repository/freerasp")
        }
        // Transitive deps of freeRASP (fingerprint-android, truetime-android)
        maven {
            url = uri("https://jitpack.io")
            content {
                includeGroup("com.github.fingerprintjs")
                includeGroup("com.github.instacart")
            }
        }
    }
}

rootProject.name = "BSB New Mobile"
includeBuild("buildLogic")
include(":app")
include(":core")
include(":coreNetwork")
include(":shared")
include(":navigation")
include(":coreUi")
include(":membership")
include(":authorization")
include(":dashboard")
include(":accountSummary")
include(":transfer")
include(":qris")
include(":transaction")
include(":customerOnBoarding")

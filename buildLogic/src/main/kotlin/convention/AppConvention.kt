package convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.BuildConfigField
import config.AppFlavor
import config.ProjectConfig
import config.VersionHandler
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import utils.applyPlugin
import utils.envProperty
import utils.implementation
import utils.implementationBundle
import utils.signingCredentials

class AppConvention : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugin("android-application")

            extensions.configure<ApplicationExtension> {
                compileSdk = ProjectConfig.COMPILE_SDK

                defaultConfig {
                    applicationId = ProjectConfig.APP_ID
                    versionCode = VersionHandler.generateVersionCode(target)
                    minSdk = ProjectConfig.MIN_SDK
                    targetSdk = ProjectConfig.TARGET_SDK
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                    manifestPlaceholders["deepLinkScheme"] = providers.gradleProperty("deepLink.scheme").get()
                    manifestPlaceholders["deepLinkHost"] = providers.gradleProperty("deepLink.host").get()
                    // blacklist or whitelist, see SecureScreenConfig
                    buildConfigField(
                        "String",
                        "SECURE_SCREEN_MODE",
                        "\"${providers.gradleProperty("secureScreen.mode").getOrElse("whitelist")}\"",
                    )
                }

                compileOptions {
                    sourceCompatibility = ProjectConfig.javaVersion
                    targetCompatibility = ProjectConfig.javaVersion
                }

                flavorDimensions += AppFlavor.DIMENSION
                productFlavors {
                    AppFlavor.entries.forEach { flavor ->
                        create(flavor.flavorName) {
                            dimension = AppFlavor.DIMENSION
                            flavor.applicationIdSuffix?.let { applicationIdSuffix = it }
                            resValue("string", "app_name", flavor.appName)
                            // Debug keeps the default debug key because a build type's config wins
                            signingCredentials(
                                flavor.name,
                                "RELEASE"
                            )?.let { (storeFile, storePassword, keyAlias, keyPassword) ->
                                signingConfig =
                                    signingConfigs.maybeCreate(flavor.flavorName).apply {
                                        this.storeFile = rootProject.file(storeFile)
                                        this.storePassword = storePassword
                                        this.keyAlias = keyAlias
                                        this.keyPassword = keyPassword
                                }
                            }
                        }
                    }
                }

                buildTypes {
                    getByName("debug") {
                        isDebuggable = true
                    }
                    getByName("release") {
                        isMinifyEnabled = true
                        isShrinkResources = true
                        optimization {
                            enable = true
                        }
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }

                buildFeatures {
                    buildConfig = true
                    resValues = true
                }
            }

            extensions.configure<ApplicationAndroidComponentsExtension> {
                onVariants { variant ->
                    val versionName = VersionHandler.generateVersionName(
                        variantName = variant.name,
                        isProductionRelease = variant.flavorName == AppFlavor.PROD.flavorName &&
                                variant.buildType == "release",
                    )
                    variant.outputs.forEach { it.versionName.set(versionName) }

                    val flavorKey = variant.flavorName.orEmpty().uppercase()
                    // Read from env.properties, see env.properties.example
                    mapOf(
                        "RASP_CERT_HASHES" to "RASP_CERT_HASHES_$flavorKey",
                        "RASP_WATCHER_EMAIL" to "RASP_WATCHER_EMAIL",
                    ).forEach { (field, key) ->
                        variant.buildConfigFields?.put(
                            field,
                            envProperty(key).map { value ->
                                val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
                                BuildConfigField("String", "\"$escaped\"", null)
                            },
                        )
                    }
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_21)
                    freeCompilerArgs.add("-Xexplicit-backing-fields")
                }
            }

            with(target) {
                implementation("androidx-core-ktx")
                implementation("timber")
                implementation("tink")
                implementation("kotlinx-collections-immutable")
                implementation("kotlinx-coroutines-android")
                implementation("kotlinx-datetime")
                implementationBundle("paging")
                implementationBundle("lifecycle")
                implementationBundle("datastore")
                implementation("androidx-biometric")
                implementation("nucleo-security")
                implementation("androidx-lifecycle-process")
            }
        }
    }
}

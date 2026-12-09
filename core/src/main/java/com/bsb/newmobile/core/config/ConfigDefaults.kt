package com.bsb.newmobile.core.config

import com.bsb.newmobile.core.utils.JsonLoader
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-app remote config defaults from core/src/main/assets/remote_config_defaults.json,
 * shared by all flavors because each flavor has its own Firebase project.
 * Read synchronously, unlike setDefaultsAsync, so they are ready for the very first lookup.
 */
@Singleton
class ConfigDefaults @Inject constructor(
    private val jsonLoader: JsonLoader,
    private val json: Json,
) {
    private val values: Map<String, String> by lazy {
        runCatching {
            json.parseToJsonElement(jsonLoader.loadJsonFromAssets(DEFAULTS_PATH)).jsonObject
                .mapValues { (_, value) -> (value as? JsonPrimitive)?.content ?: value.toString() }
        }.onFailure { Timber.e(it, "Failed to read remote config defaults") }
            .getOrDefault(emptyMap())
    }

    /** Returns the raw value like Remote Config does, so objects come back as a JSON string. */
    fun getString(key: String): String = values[key].orEmpty()

    private companion object {
        // TODO: Once the pins are issued, fill cfg_dynamic_ssl_pinning.pairs and set flag_ssl_pinning
        //  to "true" in the defaults file. Bump lastUpdatedAt too, and keep a backup pin per domain.
        const val DEFAULTS_PATH = "remote_config_defaults.json"
    }
}

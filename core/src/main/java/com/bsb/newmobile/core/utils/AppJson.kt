package com.bsb.newmobile.core.utils

import kotlinx.serialization.json.Json

/**
 * Single app-wide [Json] configuration. Injected through Hilt via `AppModule.provideJson`;
 * reference it directly only where injection isn't possible (top-level functions, unit tests).
 */
val AppJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    encodeDefaults = false
    useAlternativeNames = false
    prettyPrint = true
}

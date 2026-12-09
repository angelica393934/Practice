package com.bsb.newmobile.core.analytics

import kotlinx.serialization.Serializable

@Serializable
enum class EventType(val eventName: String) {
    EVENT("event_name"),
    DEEPLINK("deeplink"),
    SCREEN_VIEW("screen_view"),
    API_SUCCESS("api_success"),
    API_FAILED("api_failed");

    override fun toString(): String = eventName
}

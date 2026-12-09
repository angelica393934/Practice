package com.bsb.newmobile.core.eventbus.event

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.EventBusHandler

sealed class ApiErrorEvent(val errorCode: String) {

}

class ApiErrorEventHandler : EventBusHandler<ApiErrorEvent> {
    override suspend fun publish(data: ApiErrorEvent) {
        EventBus.publish(data)
    }

    override suspend fun subscribe(onEventReceived: (ApiErrorEvent) -> Unit) {
        EventBus.subscribe<ApiErrorEvent> { silentPushEvent ->
            onEventReceived.invoke(silentPushEvent)
        }
    }
}

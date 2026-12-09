package com.bsb.newmobile.core.eventbus.event

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.EventBusHandler
import com.bsb.newmobile.core.extensions.emptyString

data class ApiSuccessEvent(val url: String = emptyString())

class ApiSuccessEventHandler : EventBusHandler<ApiSuccessEvent> {
    override suspend fun publish(data: ApiSuccessEvent) {
        EventBus.publish(data)
    }

    override suspend fun subscribe(onEventReceived: (ApiSuccessEvent) -> Unit) {
        EventBus.subscribe<ApiSuccessEvent> { pushEvent ->
            onEventReceived.invoke(pushEvent)
        }
    }
}

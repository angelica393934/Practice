package com.bsb.newmobile.core.eventbus.event

import com.bsb.newmobile.core.eventbus.EventBus
import com.bsb.newmobile.core.eventbus.EventBusHandler

data object SessionExpiredEvent

class SessionExpiredEventHandler : EventBusHandler<SessionExpiredEvent> {
    override suspend fun publish(data: SessionExpiredEvent) {
        EventBus.publish(data)
    }

    override suspend fun subscribe(onEventReceived: (SessionExpiredEvent) -> Unit) {
        EventBus.subscribe<SessionExpiredEvent> { pushEvent ->
            onEventReceived.invoke(pushEvent)
        }
    }
}

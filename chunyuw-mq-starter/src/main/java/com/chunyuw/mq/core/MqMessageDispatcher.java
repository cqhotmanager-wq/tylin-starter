package com.chunyuw.mq.core;

import java.util.Collection;
import java.util.List;

/**
 * MQ 消息分发器。
 *
 * @author reagan
 * @since 1.0.0
 */
public class MqMessageDispatcher {

    private final List<MqMessageHandler<?>> handlers;

    public MqMessageDispatcher(Collection<MqMessageHandler<?>> handlers) {
        this.handlers = handlers == null ? List.of() : List.copyOf(handlers);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void dispatch(MqMessageEnvelope<?> message) throws Exception {
        for (MqMessageHandler handler : handlers) {
            if (handler.supports(message)) {
                handler.onMessage(message);
            }
        }
    }
}

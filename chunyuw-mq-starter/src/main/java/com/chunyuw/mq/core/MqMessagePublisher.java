package com.chunyuw.mq.core;

/**
 * MQ 消息发布接口。
 *
 * @author reagan
 * @since 1.0.0
 */
public interface MqMessagePublisher {

    /**
     * 发布 MQ 消息。
     *
     * @param message 消息信封
     */
    void publish(MqMessageEnvelope<?> message);
}

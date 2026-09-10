package com.chunyuw.mq.core;

import com.chunyuw.mq.config.MqProperties;

import java.util.Map;

/**
 * MQ 消息发布模板基类。
 *
 * <p>公共的消息校验和入站消息归一化逻辑统一放在父类，具体 Kafka / RocketMQ 实现只关注各自发送方式。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public abstract class AbstractMqMessagePublisher implements MqMessagePublisher {

    protected final MqMessageDispatcher dispatcher;
    protected final MqProperties properties;

    protected AbstractMqMessagePublisher(MqProperties properties, MqMessageDispatcher dispatcher) {
        this.properties = properties;
        this.dispatcher = dispatcher;
    }

    @Override
    public final void publish(MqMessageEnvelope<?> message) {
        if (message == null) {
            throw new IllegalArgumentException("MQ 消息不能为空");
        }
        doPublish(message);
    }

    protected abstract void doPublish(MqMessageEnvelope<?> message);

    protected final void dispatchInboundMessage(MqMessageEnvelope<?> message, String fallbackTopic, String fallbackKey) {
        if (message == null) {
            throw new IllegalStateException("MQ 消息不能为空");
        }
        try {
            dispatcher.dispatch(normalizeInboundMessage(message, fallbackTopic, fallbackKey));
        } catch (Exception e) {
            throw new IllegalStateException("MQ 消息分发失败", e);
        }
    }

    protected final MqMessageEnvelope<?> normalizeInboundMessage(MqMessageEnvelope<?> message,
                                                                 String fallbackTopic,
                                                                 String fallbackKey) {
        if (message.getTopic() == null) {
            message.setTopic(fallbackTopic);
        }
        if (message.getKey() == null) {
            message.setKey(fallbackKey);
        }
        if (message.getHeaders() == null) {
            message.setHeaders(Map.of());
        }
        return message;
    }
}

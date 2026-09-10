package com.chunyuw.mq.core;

import lombok.Data;

import java.util.Map;

/**
 * MQ 消息信封。
 *
 * <p>用于承载 Kafka、RocketMQ 的通用消息字段，避免业务代码直接绑定具体 broker 消息对象。</p>
 *
 * @param <T> 载荷类型
 * @author reagan
 * @since 1.0.0
 */
@Data
public class MqMessageEnvelope<T> {

    private String topic;
    private String key;
    private String tag;
    private T payload;
    private Map<String, String> headers;
    private Map<String, String> properties;

    public MqMessageEnvelope() {
    }

    public MqMessageEnvelope(String topic, String key, String tag, T payload,
                            Map<String, String> headers, Map<String, String> properties) {
        this.topic = topic;
        this.key = key;
        this.tag = tag;
        this.payload = payload;
        this.headers = headers;
        this.properties = properties;
    }
}

package com.chunyuw.mqtt.core;

import java.util.Map;

/**
 * MQTT 消息统一模型。
 *
 * @param topic          主题
 * @param payload        字节载荷
 * @param qos            服务质量
 * @param retain         保留标记
 * @param userProperties 用户属性
 */
public record MqttMessage(String topic, byte[] payload, int qos, boolean retain, Map<String, String> userProperties) {
}

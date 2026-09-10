package com.chunyuw.mqtt.core;

import com.chunyuw.mqtt.config.MqttProperties;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * MQTT 订阅方法处理器。
 *
 * @author reagan
 * @since 1.0.0
 */
public final class MqttMethodHandler {
    private final Object bean;
    private final Method method;
    private final MqttProperties properties;

    public MqttMethodHandler(Object bean, Method method, MqttProperties properties) {
        this.bean = bean;
        this.method = method;
        this.properties = properties;
        method.setAccessible(true);
        validate();
    }

    private void validate() {
        for (Class<?> type : method.getParameterTypes()) {
            if (type != MqttMessage.class && type != String.class && type != byte[].class
                    && type != int.class && type != Integer.class && type != boolean.class && type != Boolean.class
                    && type != Map.class)
                throw new IllegalArgumentException("不支持的 MQTT 处理方法参数: " + type.getName());
        }
    }

    public void invoke(MqttMessage message) {
        try {
            Object[] args = new Object[method.getParameterCount()];
            Class<?>[] types = method.getParameterTypes();
            for (int i = 0; i < types.length; i++) {
                Class<?> type = types[i];
                if (type == MqttMessage.class) args[i] = message;
                else if (type == byte[].class) args[i] = message.payload();
                else if (type == String.class) args[i] = new String(message.payload(), StandardCharsets.UTF_8);
                else if (type == int.class || type == Integer.class) args[i] = message.qos();
                else if (type == boolean.class || type == Boolean.class) args[i] = message.retain();
                else args[i] = message.userProperties();
            }
            method.invoke(bean, args);
        } catch (Exception e) {
            throw new IllegalStateException("MQTT 消息处理失败，主题: " + message.topic(), e);
        }
    }
}

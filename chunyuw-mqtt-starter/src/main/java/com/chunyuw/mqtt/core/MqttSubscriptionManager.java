package com.chunyuw.mqtt.core;

import com.chunyuw.mqtt.annotation.MqttSubscribe;
import com.chunyuw.mqtt.config.MqttProperties;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * MQTT 订阅注册与消息路由核心。
 *
 * @author reagan
 * @since 1.0.0
 */
public class MqttSubscriptionManager {

    private static final Logger log = LoggerFactory.getLogger(MqttSubscriptionManager.class);

    private final Mqtt5AsyncClient client;
    private final MqttProperties properties;
    private final List<Subscription> subscriptions = new ArrayList<>();

    /**
     * 创建 MQTT 订阅管理器。
     *
     * @param client MQTT 异步客户端
     * @param context Spring 应用上下文
     * @param properties MQTT 配置属性
     */
    public MqttSubscriptionManager(Mqtt5AsyncClient client, ApplicationContext context, MqttProperties properties) {
        this.client = client;
        this.properties = properties;
        context.getBeansWithAnnotation(org.springframework.stereotype.Component.class);
        context.getBeansOfType(Object.class).values().forEach(bean -> {
            for (var method : bean.getClass().getMethods()) {
                var annotation = method.getAnnotation(MqttSubscribe.class);
                if (annotation != null) {
                    subscriptions.add(new Subscription(annotation, new MqttMethodHandler(bean, method, properties)));
                }
            }
        });
    }

    /**
     * 订阅所有带有 {@link MqttSubscribe} 注解的方法。
     */
    public void subscribeAll() {
        for (Subscription subscription : subscriptions) {
            String filter = subscription.annotation.topic();
            if (!subscription.annotation.sharedGroup().isBlank()) {
                filter = "$share/" + subscription.annotation.sharedGroup() + "/" + filter;
            }
            client.subscribeWith().topicFilter(filter).qos(subscription.annotation.qos())
                    .callback(publish -> {
                        try {
                            byte[] payload = publish.getPayload().map(MqttSubscriptionManager::copyPayload)
                                    .orElseGet(() -> new byte[0]);
                            subscription.handler.invoke(new MqttMessage(publish.getTopic().toString(), payload,
                                    publish.getQos().getCode(), publish.isRetain(), java.util.Map.of()));
                        } catch (RuntimeException ex) {
                            log.error("MQTT 消息处理失败，主题: {}", publish.getTopic(), ex);
                            if (properties.isStopOnHandlerError()) {
                                throw ex;
                            }
                        }
                    }).send();
        }
    }

    /**
     * 取消所有已注册主题的订阅。
     */
    public void unsubscribeAll() {
        for (Subscription subscription : subscriptions) {
            try {
                client.unsubscribeWith().topicFilter(subscription.annotation.topic()).send();
            } catch (Exception ignored) {
            }
        }
    }

    static byte[] copyPayload(ByteBuffer payloadBuffer) {
        ByteBuffer readableBuffer = payloadBuffer.asReadOnlyBuffer();
        byte[] payload = new byte[readableBuffer.remaining()];
        readableBuffer.get(payload);
        return payload;
    }

    private record Subscription(MqttSubscribe annotation, MqttMethodHandler handler) {
    }
}

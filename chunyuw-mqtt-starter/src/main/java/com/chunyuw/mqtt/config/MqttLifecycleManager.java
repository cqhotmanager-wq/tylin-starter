package com.chunyuw.mqtt.config;

import com.chunyuw.mqtt.core.MqttSubscriptionManager;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

/**
 * 管理 MQTT 客户端启动、订阅和关闭生命周期。
 *
 * @author reagan
 * @since 1.0.0
 */
public class MqttLifecycleManager {
    private final Mqtt5AsyncClient client;
    private final MqttSubscriptionManager manager;

    public MqttLifecycleManager(Mqtt5AsyncClient client, MqttSubscriptionManager manager) {
        this.client = client;
        this.manager = manager;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        manager.subscribeAll();
    }

    @PreDestroy
    public void stop() {
        manager.unsubscribeAll();
        if (client.getState().isConnected()) client.disconnect();
    }
}

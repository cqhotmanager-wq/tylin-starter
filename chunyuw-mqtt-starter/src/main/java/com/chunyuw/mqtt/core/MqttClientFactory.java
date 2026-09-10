package com.chunyuw.mqtt.core;

import com.chunyuw.mqtt.config.MqttProperties;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;

import java.nio.charset.StandardCharsets;

/**
 * HiveMQ MQTT 5 客户端工厂。
 *
 * @author reagan
 * @since 1.0.0
 */
public class MqttClientFactory {
    public Mqtt5AsyncClient create(MqttProperties properties) {
        properties.validate();
        var builder = Mqtt5Client.builder()
                .identifier(properties.getClientId())
                .serverHost(properties.getHost())
                .serverPort(properties.getPort());
        if (properties.isTls()) builder.sslWithDefaultConfig();
        if (properties.isAutomaticReconnect()) {
            builder.automaticReconnectWithDefaultConfig();
        }
        Mqtt5AsyncClient client = builder.buildAsync();
        if (properties.getUsername() != null) {
            client.connectWith().simpleAuth()
                    .username(properties.getUsername())
                    .password(properties.getPassword() == null ? new byte[0] : properties.getPassword().getBytes(StandardCharsets.UTF_8))
                    .applySimpleAuth().send();
        } else {
            client.connect();
        }
        return client;
    }
}

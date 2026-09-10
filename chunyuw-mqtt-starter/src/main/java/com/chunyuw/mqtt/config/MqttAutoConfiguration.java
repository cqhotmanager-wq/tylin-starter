package com.chunyuw.mqtt.config;

import com.chunyuw.mqtt.core.MqttClientFactory;
import com.chunyuw.mqtt.core.MqttSubscriptionManager;
import com.hivemq.client.mqtt.mqtt5.Mqtt5AsyncClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

/**
 * MQTT 自动配置。
 *
 * @author reagan
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(MqttProperties.class)
@ConditionalOnProperty(prefix = "app.mqtt", name = "enabled", havingValue = "true")
public class MqttAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    MqttClientFactory mqttClientFactory() {
        return new MqttClientFactory();
    }

    @Bean
    @ConditionalOnMissingBean
    Mqtt5AsyncClient mqttClient(MqttClientFactory factory, MqttProperties properties) {
        return factory.create(properties);
    }

    @Bean
    @Lazy
    @ConditionalOnMissingBean
    MqttSubscriptionManager mqttSubscriptionManager(Mqtt5AsyncClient client, ApplicationContext context, MqttProperties properties) {
        return new MqttSubscriptionManager(client, context, properties);
    }

    @Bean
    MqttLifecycleManager mqttLifecycleManager(Mqtt5AsyncClient client, MqttSubscriptionManager manager) {
        return new MqttLifecycleManager(client, manager);
    }
}

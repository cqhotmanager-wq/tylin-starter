package com.chunyuw.mqtt;

import com.chunyuw.mqtt.config.MqttProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MqttPropertiesTest {
    @Test
    void rejectsInvalidPort() {
        MqttProperties properties = new MqttProperties();
        properties.setPort(70000);
        assertThrows(IllegalArgumentException.class, properties::validate);
    }
}

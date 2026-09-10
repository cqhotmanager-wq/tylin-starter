package com.chunyuw.mqtt;

import com.chunyuw.mqtt.config.MqttProperties;
import com.chunyuw.mqtt.core.MqttMessage;
import com.chunyuw.mqtt.core.MqttMethodHandler;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MqttMethodHandlerTest {
    @Test
    void injectsSupportedArguments() {
        var target = new Target();
        var method = Target.class.getDeclaredMethods()[0];
        new MqttMethodHandler(target, method, new MqttProperties())
                .invoke(new MqttMessage("a/b", "hello".getBytes(), 1, true, Map.of()));
        assertEquals("hello", target.value);
    }

    static class Target {
        String value;

        public void handle(String message) {
            value = message;
        }
    }
}

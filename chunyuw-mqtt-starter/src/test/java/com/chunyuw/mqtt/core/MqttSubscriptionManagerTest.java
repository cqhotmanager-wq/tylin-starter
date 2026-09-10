package com.chunyuw.mqtt.core;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * MQTT 订阅管理器测试。
 *
 * @author reagan
 * @since 1.0.0
 */
class MqttSubscriptionManagerTest {

    @Test
    void copyPayloadSupportsReadOnlyBuffer() {
        ByteBuffer readOnlyBuffer = ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8)).asReadOnlyBuffer();

        byte[] payload = MqttSubscriptionManager.copyPayload(readOnlyBuffer);

        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), payload);
    }

    @Test
    void copyPayloadDoesNotChangeOriginalPosition() {
        ByteBuffer buffer = ByteBuffer.wrap("abcdef".getBytes(StandardCharsets.UTF_8));
        buffer.position(2);
        ByteBuffer readOnlyBuffer = buffer.asReadOnlyBuffer();

        byte[] payload = MqttSubscriptionManager.copyPayload(readOnlyBuffer);

        assertArrayEquals("cdef".getBytes(StandardCharsets.UTF_8), payload);
        assertEquals(2, readOnlyBuffer.position());
    }
}

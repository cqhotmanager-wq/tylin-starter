package com.chunyuw.mq;

import com.chunyuw.common.json.JSON;
import com.chunyuw.mq.core.MqMessageEnvelope;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MqMessageEnvelopeTest {

    @Test
    void keepsMessageFieldsAcrossJsonRoundTrip() throws Exception {
        MqMessageEnvelope<String> source = new MqMessageEnvelope<>(
                "demo.topic", "key-1", "tag-a", "payload",
                Map.of("traceId", "t-1"), Map.of("businessId", "b-1")
        );
        String json = JSON.marshal(source);
        MqMessageEnvelope<?> target = JSON.unmarshal(json, MqMessageEnvelope.class);

        assertEquals(source.getTopic(), target.getTopic());
        assertEquals(source.getKey(), target.getKey());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getPayload(), target.getPayload());
        assertEquals(source.getHeaders(), target.getHeaders());
        assertEquals(source.getProperties(), target.getProperties());
    }
}

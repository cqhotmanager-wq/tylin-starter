package com.chunyuw.mq.broker;

import com.chunyuw.common.json.JSON;
import com.chunyuw.mq.config.MqProperties;
import com.chunyuw.mq.core.AbstractMqMessagePublisher;
import com.chunyuw.mq.core.MqMessageDispatcher;
import com.chunyuw.mq.core.MqMessageEnvelope;
import com.chunyuw.mq.core.MqMessagePublisher;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Kafka MQ 消息发布与接收适配器。
 *
 * @author reagan
 * @since 1.0.0
 */
public class KafkaMqMessagePublisher extends AbstractMqMessagePublisher {

    private final KafkaTemplate<String, Object> template;

    public KafkaMqMessagePublisher(KafkaTemplate<String, Object> template, MqProperties properties,
                                   MqMessageDispatcher dispatcher) {
        super(properties, dispatcher);
        this.template = template;
    }

    @Override
    protected void doPublish(MqMessageEnvelope<?> message) {
        try {
            String topic = message.getTopic() == null ? properties.getKafka().getTopic() : message.getTopic();
            template.send(topic, message.getKey(), JSON.marshal(message));
        } catch (Exception e) {
            throw new IllegalStateException("Kafka MQ 消息发布失败", e);
        }
    }

    @KafkaListener(topics = "#{@mqKafkaTopic}", groupId = "#{@mqKafkaConsumerGroup}")
    public void onMessage(ConsumerRecord<String, String> record) throws Exception {
        if (record.value() != null) {
            MqMessageEnvelope<?> message = JSON.unmarshal(record.value(), MqMessageEnvelope.class);
            dispatchInboundMessage(message, record.topic(), record.key());
        }
    }
}

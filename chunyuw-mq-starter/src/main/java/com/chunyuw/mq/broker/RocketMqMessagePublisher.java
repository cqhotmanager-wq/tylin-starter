package com.chunyuw.mq.broker;

import com.chunyuw.common.json.JSON;
import com.chunyuw.mq.config.MqProperties;
import com.chunyuw.mq.core.AbstractMqMessagePublisher;
import com.chunyuw.mq.core.MqMessageDispatcher;
import com.chunyuw.mq.core.MqMessageEnvelope;
import com.chunyuw.mq.core.MqMessagePublisher;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

/**
 * RocketMQ MQ 消息发布与接收适配器。
 *
 * @author reagan
 * @since 1.0.0
 */
@RocketMQMessageListener(topic = "#{@mqRocketTopic}", consumerGroup = "#{@mqRocketConsumerGroup}")
public class RocketMqMessagePublisher extends AbstractMqMessagePublisher implements RocketMQListener<String> {

    private final RocketMQTemplate template;

    public RocketMqMessagePublisher(RocketMQTemplate template, MqProperties properties, MqMessageDispatcher dispatcher) {
        super(properties, dispatcher);
        this.template = template;
    }

    @Override
    protected void doPublish(MqMessageEnvelope<?> message) {
        try {
            String topic = message.getTopic() == null ? properties.getRocket().getTopic() : message.getTopic();
            String tag = message.getTag() == null ? properties.getRocket().getTag() : message.getTag();
            String destination = tag == null || tag.isBlank() ? topic : topic + ":" + tag;
            template.convertAndSend(destination, JSON.marshal(message));
        } catch (Exception e) {
            throw new IllegalStateException("RocketMQ MQ 消息发布失败", e);
        }
    }

    @Override
    public void onMessage(String message) {
        try {
            dispatchInboundMessage(JSON.unmarshal(message, MqMessageEnvelope.class), properties.getRocket().getTopic(), null);
        } catch (Exception e) {
            throw new IllegalStateException("RocketMQ MQ 消息处理失败", e);
        }
    }
}

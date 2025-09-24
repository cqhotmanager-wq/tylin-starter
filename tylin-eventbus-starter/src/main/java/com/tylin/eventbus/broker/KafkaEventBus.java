package com.tylin.eventbus.broker;

import com.tylin.common.json.JSON;
import com.tylin.eventbus.config.EventBusProperties;
import com.tylin.eventbus.core.EventBus;
import com.tylin.eventbus.core.EventDispatcher;
import com.tylin.eventbus.core.EventMessage;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * 基于Kafka的事件总线实现
 * 
 * <p>使用Apache Kafka作为消息中间件实现事件总线功能。该实现支持：
 * <ul>
 *   <li>事件发布：将事件序列化为JSON并发送到Kafka主题</li>
 *   <li>事件消费：监听Kafka主题，接收事件并分发到相应的处理器</li>
 *   <li>配置化：通过EventBusProperties配置Kafka相关参数</li>
 * </ul></p>
 * 
 * <p>该实现使用Spring Kafka提供的KafkaTemplate进行消息发送，
 * 使用@KafkaListener注解进行消息消费。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class KafkaEventBus implements EventBus {

    /**
     * Kafka模板，用于发送消息到Kafka主题
     */
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    /**
     * 事件总线配置属性
     */
    private final EventBusProperties properties;
    
    /**
     * 事件分发器，负责将接收到的事件路由到相应的处理器
     */
    private final EventDispatcher dispatcher;

    /**
     * 构造函数
     * 
     * @param kafkaTemplate Kafka消息发送模板
     * @param properties 事件总线配置属性
     * @param dispatcher 事件分发器
     */
    public KafkaEventBus(KafkaTemplate<String, Object> kafkaTemplate, EventBusProperties properties, EventDispatcher dispatcher) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
        this.dispatcher = dispatcher;
    }

    /**
     * 发布事件到Kafka主题
     * 
     * <p>将事件消息序列化为JSON格式，然后发送到配置的Kafka主题。
     * 如果序列化或发送过程中发生异常，当前实现会忽略异常（建议在生产环境中添加适当的日志记录）。</p>
     * 
     * @param event 要发布的事件消息
     */
    @Override
    public void publish(EventMessage<?> event) {
        try {
            String payload = JSON.marshal(event);
            kafkaTemplate.send(properties.getKafka().getTopic(), payload);
        } catch (Exception e) {
            // TODO: 在生产环境中应该记录日志而不是忽略异常
            // ignore or log
        }
    }

    /**
     * 消费Kafka消息并处理事件
     * 
     * <p>使用@KafkaListener注解监听配置的Kafka主题，当接收到消息时：
     * <ol>
     *   <li>将JSON消息反序列化为EventMessage对象</li>
     *   <li>使用事件分发器将事件路由到相应的处理器</li>
     * </ol></p>
     * 
     * <p>主题和消费者组通过SpEL表达式从Spring容器中获取，支持动态配置。</p>
     * 
     * @param record Kafka消费者记录，包含消息的键值对
     * @throws Exception 当事件处理过程中发生异常时抛出
     */
    @KafkaListener(topics = "#{@eventKafkaTopics}", groupId = "#{@eventKafkaGroupId}")
    public void onMessage(ConsumerRecord<String, String> record) throws Exception {
        String value = record.value();
        if (value != null) {
            EventMessage<?> event = JSON.unmarshal(value, EventMessage.class);
            if (event != null) {
                dispatcher.dispatch(event);
            }
        }
    }
}



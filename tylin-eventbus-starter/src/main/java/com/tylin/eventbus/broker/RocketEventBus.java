package com.tylin.eventbus.broker;

import com.tylin.common.json.JSON;
import com.tylin.eventbus.config.EventBusProperties;
import com.tylin.eventbus.core.EventBus;
import com.tylin.eventbus.core.EventDispatcher;
import com.tylin.eventbus.core.EventMessage;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

/**
 * 基于RocketMQ的事件总线实现
 * 
 * <p>使用Apache RocketMQ作为消息中间件实现事件总线功能。该实现支持：
 * <ul>
 *   <li>事件发布：将事件序列化为JSON并发送到RocketMQ主题</li>
 *   <li>事件消费：监听RocketMQ主题，接收事件并分发到相应的处理器</li>
 *   <li>配置化：通过EventBusProperties配置RocketMQ相关参数</li>
 *   <li>标签支持：支持使用标签进行消息过滤和路由</li>
 * </ul></p>
 * 
 * <p>该实现使用Spring RocketMQ提供的RocketMQTemplate进行消息发送，
 * 使用@RocketMQMessageListener注解进行消息消费。支持主题和标签的组合使用。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@RocketMQMessageListener(consumerGroup = "#{@eventRocketConsumerGroup}", topic = "#{@eventRocketTopic}")
public class RocketEventBus implements EventBus, RocketMQListener<String> {

    /**
     * RocketMQ模板，用于发送消息到RocketMQ主题
     */
    private final RocketMQTemplate rocketMQTemplate;
    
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
     * @param rocketMQTemplate RocketMQ消息发送模板
     * @param properties 事件总线配置属性
     * @param dispatcher 事件分发器
     */
    public RocketEventBus(RocketMQTemplate rocketMQTemplate, EventBusProperties properties, EventDispatcher dispatcher) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.properties = properties;
        this.dispatcher = dispatcher;
    }

    /**
     * 发布事件到RocketMQ主题
     * 
     * <p>将事件消息序列化为JSON格式，然后发送到配置的RocketMQ主题。
     * 如果配置了标签，则使用"主题:标签"的格式作为目标地址。
     * 如果序列化或发送过程中发生异常，当前实现会忽略异常（建议在生产环境中添加适当的日志记录）。</p>
     * 
     * @param event 要发布的事件消息
     */
    @Override
    public void publish(EventMessage<?> event) {
        String destination = properties.getRocket().getTopic();
        if (properties.getRocket().getTag() != null && !properties.getRocket().getTag().isEmpty()) {
            destination = destination + ":" + properties.getRocket().getTag();
        }
        try {
            String json = JSON.marshal(event);
            rocketMQTemplate.convertAndSend(destination, json);
        } catch (Exception e) {
            // TODO: 在生产环境中应该记录日志而不是忽略异常
            // ignore or log
        }
    }

    /**
     * 消费RocketMQ消息并处理事件
     * 
     * <p>实现RocketMQListener接口，当接收到消息时：
     * <ol>
     *   <li>将JSON消息反序列化为EventMessage对象</li>
     *   <li>使用事件分发器将事件路由到相应的处理器</li>
     * </ol></p>
     * 
     * <p>主题和消费者组通过SpEL表达式从Spring容器中获取，支持动态配置。
     * 如果事件处理过程中发生异常，当前实现会忽略异常。</p>
     * 
     * @param json 从RocketMQ主题接收到的JSON格式消息
     */
    @Override
    public void onMessage(String json) {
        try {
            EventMessage<?> event = JSON.unmarshal(json, EventMessage.class);
            dispatcher.dispatch(event);
        } catch (Exception ignored) {
            // TODO: 在生产环境中应该记录日志而不是忽略异常
        }
    }
}



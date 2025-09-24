package com.tylin.eventbus.broker;

import com.tylin.common.json.JSON;
import com.tylin.eventbus.config.EventBusProperties;
import com.tylin.eventbus.core.EventBus;
import com.tylin.eventbus.core.EventDispatcher;
import com.tylin.eventbus.core.EventMessage;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * 基于RabbitMQ的事件总线实现
 * 
 * <p>使用RabbitMQ作为消息中间件实现事件总线功能。该实现支持：
 * <ul>
 *   <li>事件发布：将事件序列化为JSON并发送到RabbitMQ交换机</li>
 *   <li>事件消费：监听RabbitMQ队列，接收事件并分发到相应的处理器</li>
 *   <li>配置化：通过EventBusProperties配置RabbitMQ相关参数</li>
 * </ul></p>
 * 
 * <p>该实现使用Spring AMQP提供的RabbitTemplate进行消息发送，
 * 使用@RabbitListener注解进行消息消费。支持主题交换机模式，
 * 通过路由键实现灵活的消息路由。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class RabbitEventBus implements EventBus {

    /**
     * RabbitMQ模板，用于发送消息到RabbitMQ交换机
     */
    private final RabbitTemplate rabbitTemplate;
    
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
     * @param rabbitTemplate RabbitMQ消息发送模板
     * @param properties 事件总线配置属性
     * @param dispatcher 事件分发器
     */
    public RabbitEventBus(RabbitTemplate rabbitTemplate, EventBusProperties properties, EventDispatcher dispatcher) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
        this.dispatcher = dispatcher;
    }

    /**
     * 发布事件到RabbitMQ交换机
     * 
     * <p>将事件消息序列化为JSON格式，然后发送到配置的RabbitMQ交换机。
     * 使用配置的路由键进行消息路由。如果序列化或发送过程中发生异常，
     * 当前实现会忽略异常（建议在生产环境中添加适当的日志记录）。</p>
     * 
     * @param event 要发布的事件消息
     */
    @Override
    public void publish(EventMessage<?> event) {
        try {
            String json = JSON.marshal(event);
            rabbitTemplate.convertAndSend(properties.getRabbit().getExchange(), properties.getRabbit().getRoutingKey(), json);
        } catch (Exception e) {
            // TODO: 在生产环境中应该记录日志而不是忽略异常
            // ignore or log
        }
    }

    /**
     * 消费RabbitMQ消息并处理事件
     * 
     * <p>使用@RabbitListener注解监听配置的RabbitMQ队列，当接收到消息时：
     * <ol>
     *   <li>将JSON消息反序列化为EventMessage对象</li>
     *   <li>使用事件分发器将事件路由到相应的处理器</li>
     * </ol></p>
     * 
     * <p>队列名称通过SpEL表达式从Spring容器中获取，支持动态配置。</p>
     * 
     * @param json 从RabbitMQ队列接收到的JSON格式消息
     * @throws Exception 当事件处理过程中发生异常时抛出
     */
    @RabbitListener(queues = "#{eventQueue.name}")
    public void onMessage(String json) throws Exception {
        EventMessage<?> event = JSON.unmarshal(json, EventMessage.class);
        dispatcher.dispatch(event);
    }

    /**
     * 队列、交换机和绑定的Bean定义将在自动配置中完成
     * <p>这些Bean包括：
     * <ul>
     *   <li>事件交换机（Exchange）</li>
     *   <li>事件队列（Queue）</li>
     *   <li>交换机和队列的绑定（Binding）</li>
     * </ul></p>
     */
}



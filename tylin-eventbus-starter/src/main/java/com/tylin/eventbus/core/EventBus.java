package com.tylin.eventbus.core;

/**
 * 事件总线接口
 * 
 * <p>事件总线是分布式系统中用于解耦组件间通信的核心组件。它提供了发布-订阅模式，
 * 允许生产者发布事件，消费者订阅并处理相应的事件。</p>
 * 
 * <p>该接口定义了事件发布的基本契约，具体的实现可以基于不同的消息中间件，
 * 如RabbitMQ、Kafka、RocketMQ等。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public interface EventBus {
    
    /**
     * 发布事件
     * 
     * <p>将事件消息发布到事件总线，由相应的消费者进行处理。</p>
     * 
     * @param event 要发布的事件消息，包含事件类型和载荷数据
     * @throws RuntimeException 当事件发布失败时抛出运行时异常
     */
    void publish(EventMessage<?> event);
}



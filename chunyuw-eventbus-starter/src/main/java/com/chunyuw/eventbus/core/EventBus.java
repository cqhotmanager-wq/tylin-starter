package com.chunyuw.eventbus.core;

/**
 * 事件总线接口。
 *
 * <p>事件总线是分布式系统中用于解耦组件间通信的核心组件。业务代码只面向本接口调用统一的
 * {@link #publish(EventMessage)} 方法，底层实现负责决定是使用 Spring Boot 进程内事件、MQ 分布式
 * 事件，或者两者都执行。</p>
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



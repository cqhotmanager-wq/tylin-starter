package com.chunyuw.eventbus.core;

import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

/**
 * 基于 Spring 事件机制的进程内事件总线。
 *
 * @author reagan
 * @since 1.0.0
 */
public final class SpringEventBus implements EventBus {

    private final ApplicationEventPublisher publisher;
    private final List<DistributedEventPublisher> distributedPublishers;

    /**
     * 创建本地事件总线。
     *
     * @param publisher Spring 事件发布器
     */
    public SpringEventBus(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
        this.distributedPublishers = List.of();
    }

    /**
     * 创建支持分布式扩展的事件总线。
     *
     * @param publisher             Spring 事件发布器
     * @param distributedPublishers 分布式事件发布器集合
     */
    public SpringEventBus(ApplicationEventPublisher publisher, List<DistributedEventPublisher> distributedPublishers) {
        this.publisher = publisher;
        this.distributedPublishers = distributedPublishers == null ? List.of() : List.copyOf(distributedPublishers);
    }

    /**
     * 发布事件。
     *
     * <p>统一发布入口会先触发 Spring 进程内事件，再根据当前装配到的分布式发布器决定是否将同一
     * 事件转发到 MQ 通道。</p>
     *
     * @param event 事件消息
     */
    @Override
    public void publish(EventMessage<?> event) {
        if (event != null) {
            publisher.publishEvent(event);
            distributedPublishers.forEach(distributedPublisher -> distributedPublisher.publishDistributed(event));
        }
    }
}

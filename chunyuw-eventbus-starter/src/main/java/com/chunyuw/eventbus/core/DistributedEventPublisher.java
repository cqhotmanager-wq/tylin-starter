package com.chunyuw.eventbus.core;

/**
 * 分布式事件发布扩展点。
 *
 * <p>该接口由外部分布式传输组件实现，事件总线核心不直接依赖具体 MQ 客户端。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public interface DistributedEventPublisher {

    /**
     * 发布分布式事件。
     *
     * @param event 事件消息
     */
    void publishDistributed(EventMessage<?> event);
}

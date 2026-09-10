package com.chunyuw.eventbus.core;

import org.springframework.context.event.EventListener;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 事件分发器
 *
 * <p>负责将接收到的事件消息路由到相应的处理器。它维护了一个事件类型到处理器的映射表，
 * 当接收到事件时，根据事件类型查找对应的处理器并调用其处理方法。</p>
 *
 * <p>该分发器使用线程安全的ConcurrentHashMap来存储处理器映射，支持并发访问。
 * 在构造时自动扫描并注册所有可用的EventHandler实现。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public class EventDispatcher {

    /**
     * 事件类型到处理器的映射表
     * <p>使用ConcurrentHashMap确保线程安全，支持并发的事件分发</p>
     */
    private final Map<String, EventHandler<?>> handlerByType = new ConcurrentHashMap<>();

    /**
     * 构造函数
     *
     * <p>初始化事件分发器，扫描并注册所有可用的EventHandler实现。
     * 每个处理器根据其支持的事件类型进行注册。</p>
     *
     * @param handlers 可用的EventHandler集合，可以为null或空集合
     */
    public EventDispatcher(Collection<? extends EventHandler<?>> handlers) {
        if (handlers != null) {
            for (EventHandler<?> handler : handlers) {
                if (handler.getSupportedType() != null) {
                    handlerByType.put(handler.getSupportedType(), handler);
                }
            }
        }
    }

    /**
     * 分发事件到相应的处理器
     *
     * <p>根据事件类型查找对应的处理器，如果找到则调用其onEvent方法处理事件。
     * 如果事件为null或事件类型为null，则直接返回不进行处理。</p>
     *
     * @param event 要分发的事件消息
     * @throws Exception 当处理器处理事件时抛出的异常
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void dispatch(EventMessage<?> event) throws Exception {
        if (event == null || event.getType() == null) return;
        EventHandler handler = handlerByType.get(event.getType());
        if (handler != null) {
            handler.onEvent(event);
        }
    }

    /**
     * 接收 Spring 进程内事件。
     *
     * @param event 事件消息
     * @throws Exception 处理器执行异常
     */
    @EventListener
    public void onSpringEvent(EventMessage<?> event) throws Exception {
        dispatch(event);
    }
}



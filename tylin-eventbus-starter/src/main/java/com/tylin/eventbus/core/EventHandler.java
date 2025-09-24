package com.tylin.eventbus.core;

/**
 * 事件处理器接口
 * 
 * <p>定义了事件处理的标准契约，每个处理器负责处理特定类型的事件。
 * 事件分发器根据事件类型将事件路由到相应的处理器。</p>
 * 
 * <p>处理器需要实现两个方法：
 * <ul>
 *   <li>{@link #getSupportedType()} - 返回该处理器支持的事件类型</li>
 *   <li>{@link #onEvent(EventMessage)} - 处理具体的事件</li>
 * </ul></p>
 * 
 * @author reagan
 * @since 1.0.0
 * @param <T> 处理器能够处理的事件载荷类型
 */
public interface EventHandler<T> {
    
    /**
     * 返回该处理器支持的事件类型
     * 
     * <p>事件分发器使用此方法来确定哪个处理器应该处理特定类型的事件。
     * 返回的事件类型必须与事件消息中的类型完全匹配。</p>
     * 
     * @return 支持的事件类型字符串，不能为null
     */
    String getSupportedType();
    
    /**
     * 处理事件
     * 
     * <p>当事件分发器将事件路由到此处理器时，会调用此方法进行事件处理。
     * 具体的业务逻辑应该在此方法中实现。</p>
     * 
     * @param event 要处理的事件消息
     * @throws Exception 处理过程中可能抛出的异常，调用方需要处理这些异常
     */
    void onEvent(EventMessage<T> event) throws Exception;
}



package com.tylin.eventbus.core;

import lombok.Data;

/**
 * 事件消息类
 * 
 * <p>封装了事件总线上传输的事件信息，包含事件类型和载荷数据。
 * 事件类型用于路由到相应的处理器，载荷数据包含具体的业务信息。</p>
 * 
 * <p>该类使用泛型设计，可以承载任意类型的数据，提供了类型安全的事件传输。</p>
 * 
 * @author reagan
 * @since 1.0.0
 * @param <T> 事件载荷的数据类型
 */
@Data
public class EventMessage<T> {
    
    /**
     * 业务事件类型
     * <p>用于标识事件的业务含义，事件分发器根据此类型将事件路由到相应的处理器</p>
     */
    private String type;
    
    /**
     * 事件载荷
     * <p>包含事件的具体业务数据，可以是任意类型的对象</p>
     */
    private T payload;

    /**
     * 默认构造函数
     */
    public EventMessage() {}
    
    /**
     * 带参数的构造函数
     * 
     * @param type 事件类型
     * @param payload 事件载荷
     */
    public EventMessage(String type, T payload) {
        this.type = type;
        this.payload = payload;
    }
}



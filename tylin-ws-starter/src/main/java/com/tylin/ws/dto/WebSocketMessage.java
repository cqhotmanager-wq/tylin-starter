package com.tylin.ws.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * WebSocket消息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage {
    
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 消息类型：CONNECT, DISCONNECT, MESSAGE, HEARTBEAT, SUBSCRIBE, UNSUBSCRIBE
     */
    private MessageType type;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息数据
     */
    private Object data;
    
    /**
     * 发送者ID
     */
    private String senderId;
    
    /**
     * 接收者ID
     */
    private String receiverId;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 时间戳
     */
    private LocalDateTime timestamp;
    
    /**
     * 扩展属性
     */
    private Map<String, Object> extra;
    
    /**
     * 消息类型枚举
     */
    public enum MessageType {
        CONNECT, DISCONNECT, MESSAGE, HEARTBEAT, SUBSCRIBE, UNSUBSCRIBE, GET_ONLINE_USERS
    }
}

package com.tylin.sse.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * SSE消息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SseMessage {
    
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 事件类型
     */
    private String event;
    
    /**
     * 消息内容
     */
    private String data;
    
    /**
     * 消息数据对象
     */
    private Object dataObject;
    
    /**
     * 重连时间（毫秒）
     */
    private Long retry;
    
    /**
     * 消息注释
     */
    private String comment;
    
    /**
     * 发送者ID
     */
    private String senderId;
    
    /**
     * 接收者ID
     */
    private String receiverId;
    
    /**
     * 时间戳
     */
    private LocalDateTime timestamp;
    
    /**
     * 扩展属性
     */
    private Map<String, Object> extra;
}

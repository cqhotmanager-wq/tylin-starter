package com.tylin.ws.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 推送消息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushMessage {
    
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 消息类型
     */
    private String type;
    
    /**
     * 消息标题
     */
    private String title;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息数据
     */
    private Object data;
    
    /**
     * 目标用户ID列表
     */
    private String[] targetUserIds;
    
    /**
     * 目标组ID列表
     */
    private String[] targetGroupIds;
    
    /**
     * 目标角色列表
     */
    private String[] targetRoles;
    
    /**
     * 是否广播消息
     */
    private boolean broadcast = false;
    
    /**
     * 消息优先级：LOW, NORMAL, HIGH, URGENT
     */
    private MessagePriority priority = MessagePriority.NORMAL;
    
    /**
     * 消息标签
     */
    private String[] tags;
    
    /**
     * 扩展属性
     */
    private Map<String, Object> extra;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 消息状态：PENDING, SENT, DELIVERED, READ, FAILED
     */
    private MessageStatus status = MessageStatus.PENDING;
    
    /**
     * 消息优先级枚举
     */
    public enum MessagePriority {
        LOW, NORMAL, HIGH, URGENT
    }
    
    /**
     * 消息状态枚举
     */
    public enum MessageStatus {
        PENDING, SENT, DELIVERED, READ, FAILED
    }
}


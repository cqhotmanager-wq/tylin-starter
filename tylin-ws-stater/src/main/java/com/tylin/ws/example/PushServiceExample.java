package com.tylin.ws.example;

import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.dto.SseMessage;
import com.tylin.ws.service.WebSocketService;
import com.tylin.ws.service.SseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 推送服务使用示例
 */
@Slf4j
@Component
public class PushServiceExample {
    
    @Autowired
    private WebSocketService webSocketService;
    
    @Autowired
    private SseService sseService;
    
    /**
     * 定时发送心跳消息示例
     */
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void sendHeartbeatExample() {
        log.info("发送心跳消息示例");
        
        // 通过WebSocket发送心跳
        WebSocketMessage heartbeatMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.HEARTBEAT)
                .content("系统心跳")
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.broadcast(heartbeatMessage);
        
        // 通过SSE发送心跳
        SseMessage sseHeartbeat = SseMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .event("heartbeat")
                .data("系统心跳")
                .timestamp(LocalDateTime.now())
                .build();
        
        sseService.broadcast(sseHeartbeat);
    }
    
    /**
     * 发送系统通知示例
     */
    public void sendSystemNotification(String title, String content) {
        log.info("发送系统通知: {} - {}", title, content);
        
        PushMessage notification = PushMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type("system")
                .title(title)
                .content(content)
                .broadcast(true)
                .priority(PushMessage.MessagePriority.HIGH)
                .createTime(LocalDateTime.now())
                .build();
        
        // 通过WebSocket发送
        webSocketService.sendPushMessage(notification);
        
        // 通过SSE发送
        sseService.sendPushMessage(notification);
    }
    
    /**
     * 发送用户消息示例
     */
    public void sendUserMessage(String userId, String content) {
        log.info("发送用户消息给 {}: {}", userId, content);
        
        WebSocketMessage userMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(content)
                .senderId("system")
                .receiverId(userId)
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(userId, userMessage);
        
        // 同时通过SSE发送
        SseMessage sseMessage = SseMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .event("user-message")
                .data(content)
                .senderId("system")
                .receiverId(userId)
                .timestamp(LocalDateTime.now())
                .build();
        
        sseService.sendToUser(userId, sseMessage);
    }
    
    /**
     * 发送组消息示例
     */
    public void sendGroupMessage(String groupId, String title, String content) {
        log.info("发送组消息给 {}: {} - {}", groupId, title, content);
        
        PushMessage groupMessage = PushMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type("group")
                .title(title)
                .content(content)
                .targetGroupIds(new String[]{groupId})
                .createTime(LocalDateTime.now())
                .build();
        
        webSocketService.sendPushMessage(groupMessage);
        sseService.sendPushMessage(groupMessage);
    }
    
    /**
     * 发送角色消息示例
     */
    public void sendRoleMessage(String role, String title, String content) {
        log.info("发送角色消息给 {}: {} - {}", role, title, content);
        
        PushMessage roleMessage = PushMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type("role")
                .title(title)
                .content(content)
                .targetRoles(new String[]{role})
                .createTime(LocalDateTime.now())
                .build();
        
        webSocketService.sendPushMessage(roleMessage);
        sseService.sendPushMessage(roleMessage);
    }
    
    /**
     * 主题订阅示例
     */
    public void subscribeToTopic(String userId, String topic) {
        log.info("用户 {} 订阅主题: {}", userId, topic);
        webSocketService.subscribe(userId, topic);
        sseService.subscribe(userId, topic);
    }
    
    /**
     * 发送主题消息示例
     */
    public void sendTopicMessage(String topic, String content) {
        log.info("发送主题消息到 {}: {}", topic, content);
        
        WebSocketMessage topicMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(content)
                .senderId("system")
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.sendToTopic(topic, topicMessage);
        
        SseMessage sseTopicMessage = SseMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .event("topic-message")
                .data(content)
                .senderId("system")
                .timestamp(LocalDateTime.now())
                .build();
        
        sseService.sendToTopic(topic, sseTopicMessage);
    }
    
    /**
     * 获取统计信息示例
     */
    public void printStatistics() {
        int wsOnlineCount = webSocketService.getOnlineUserCount();
        int sseOnlineCount = sseService.getOnlineUserCount();
        
        log.info("在线用户统计 - WebSocket: {}, SSE: {}, 总计: {}", 
                wsOnlineCount, sseOnlineCount, wsOnlineCount + sseOnlineCount);
        
        log.info("WebSocket在线用户: {}", webSocketService.getOnlineUserIds());
        log.info("SSE在线用户: {}", sseService.getOnlineUserIds());
    }
}

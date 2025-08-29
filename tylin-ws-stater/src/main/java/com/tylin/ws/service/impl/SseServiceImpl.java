package com.tylin.ws.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.config.SseProperties;
import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.dto.SseMessage;
import com.tylin.ws.service.SseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * SSE服务实现类
 */
@Slf4j
@Service
public class SseServiceImpl implements SseService {
    
    @Autowired
    private SseProperties properties;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ScheduledExecutorService scheduledExecutorService;
    
    // 用户SSE连接映射：userId -> SseEmitter
    private final Map<String, SseEmitter> userEmitters = new ConcurrentHashMap<>();
    
    // 用户组映射：groupId -> Set<userId>
    private final Map<String, Set<String>> userGroups = new ConcurrentHashMap<>();
    
    // 用户角色映射：role -> Set<userId>
    private final Map<String, Set<String>> userRoles = new ConcurrentHashMap<>();
    
    // 主题订阅映射：topic -> Set<userId>
    private final Map<String, Set<String>> topicSubscriptions = new ConcurrentHashMap<>();
    
    // 心跳任务映射：userId -> ScheduledFuture
    private final Map<String, ScheduledFuture<?>> heartbeatTasks = new ConcurrentHashMap<>();
    
    @Override
    public SseEmitter createConnection(String userId) {
        // 如果用户已有连接，先断开
        disconnectUser(userId);
        
        // 创建新的SSE连接
        SseEmitter emitter = new SseEmitter(properties.getConnectionTimeout());
        
        // 设置连接建立回调
        emitter.onCompletion(() -> {
            log.info("用户 {} 的SSE连接完成", userId);
            cleanupUser(userId);
        });
        
        // 设置连接超时回调
        emitter.onTimeout(() -> {
            log.warn("用户 {} 的SSE连接超时", userId);
            cleanupUser(userId);
        });
        
        // 设置连接错误回调
        emitter.onError((ex) -> {
            log.error("用户 {} 的SSE连接发生错误", userId, ex);
            cleanupUser(userId);
        });
        
        // 保存连接
        userEmitters.put(userId, emitter);
        
        // 发送连接成功消息
        try {
            SseMessage connectMessage = SseMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .event("connect")
                    .data("连接成功")
                    .timestamp(LocalDateTime.now())
                    .build();
            
            emitter.send(connectMessage);
            
            // 启动心跳任务
            startHeartbeat(userId);
            
            log.info("用户 {} 建立SSE连接", userId);
        } catch (IOException e) {
            log.error("发送连接消息失败", e);
            cleanupUser(userId);
        }
        
        return emitter;
    }
    
    @Override
    public void sendToUser(String userId, SseMessage message) {
        SseEmitter emitter = userEmitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(message);
                log.debug("发送SSE消息给用户 {}: {}", userId, message);
            } catch (IOException e) {
                log.error("发送SSE消息给用户 {} 失败", userId, e);
                cleanupUser(userId);
            }
        } else {
            log.warn("用户 {} 不在线或连接已关闭", userId);
        }
    }
    
    @Override
    public void sendToUserGroup(String groupId, SseMessage message) {
        Set<String> userIds = userGroups.get(groupId);
        if (userIds != null) {
            for (String userId : userIds) {
                sendToUser(userId, message);
            }
        }
    }
    
    @Override
    public void sendToRole(String role, SseMessage message) {
        Set<String> userIds = userRoles.get(role);
        if (userIds != null) {
            for (String userId : userIds) {
                sendToUser(userId, message);
            }
        }
    }
    
    @Override
    public void broadcast(SseMessage message) {
        for (String userId : userEmitters.keySet()) {
            sendToUser(userId, message);
        }
    }
    
    @Override
    public void sendPushMessage(PushMessage pushMessage) {
        SseMessage sseMessage = SseMessage.builder()
                .messageId(pushMessage.getMessageId())
                .event("push")
                .data(pushMessage.getContent())
                .dataObject(pushMessage.getData())
                .timestamp(LocalDateTime.now())
                .build();
        
        if (pushMessage.isBroadcast()) {
            broadcast(sseMessage);
        } else {
            // 发送给指定用户
            if (pushMessage.getTargetUserIds() != null) {
                for (String userId : pushMessage.getTargetUserIds()) {
                    sendToUser(userId, sseMessage);
                }
            }
            
            // 发送给指定用户组
            if (pushMessage.getTargetGroupIds() != null) {
                for (String groupId : pushMessage.getTargetGroupIds()) {
                    sendToUserGroup(groupId, sseMessage);
                }
            }
            
            // 发送给指定角色
            if (pushMessage.getTargetRoles() != null) {
                for (String role : pushMessage.getTargetRoles()) {
                    sendToRole(role, sseMessage);
                }
            }
        }
    }
    
    @Override
    public int getOnlineUserCount() {
        return userEmitters.size();
    }
    
    @Override
    public Set<String> getOnlineUserIds() {
        return new HashSet<>(userEmitters.keySet());
    }
    
    @Override
    public boolean isUserOnline(String userId) {
        SseEmitter emitter = userEmitters.get(userId);
        return emitter != null;
    }
    
    @Override
    public void disconnectUser(String userId) {
        cleanupUser(userId);
    }
    
    @Override
    public void sendHeartbeat(String userId) {
        SseMessage heartbeatMessage = SseMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .event("heartbeat")
                .data("ping")
                .timestamp(LocalDateTime.now())
                .build();
        
        sendToUser(userId, heartbeatMessage);
    }
    
    @Override
    public void sendToTopic(String topic, SseMessage message) {
        Set<String> subscribers = topicSubscriptions.get(topic);
        if (subscribers != null) {
            for (String userId : subscribers) {
                sendToUser(userId, message);
            }
        }
    }
    
    /**
     * 启动心跳任务
     */
    private void startHeartbeat(String userId) {
        ScheduledFuture<?> task = scheduledExecutorService.scheduleAtFixedRate(
                () -> sendHeartbeat(userId),
                properties.getHeartbeatInterval(),
                properties.getHeartbeatInterval(),
                TimeUnit.MILLISECONDS
        );
        
        heartbeatTasks.put(userId, task);
    }
    
    /**
     * 清理用户资源
     */
    private void cleanupUser(String userId) {
        // 停止心跳任务
        ScheduledFuture<?> task = heartbeatTasks.remove(userId);
        if (task != null) {
            task.cancel(false);
        }
        
        // 移除SSE连接
        SseEmitter emitter = userEmitters.remove(userId);
        if (emitter != null) {
            try {
                emitter.complete();
            } catch (Exception e) {
                log.warn("完成SSE连接时发生异常", e);
            }
        }
        
        // 清理用户相关的映射
        for (Set<String> userIds : userGroups.values()) {
            userIds.remove(userId);
        }
        for (Set<String> userIds : userRoles.values()) {
            userIds.remove(userId);
        }
        for (Set<String> userIds : topicSubscriptions.values()) {
            userIds.remove(userId);
        }
        
        log.info("清理用户 {} 的SSE连接资源", userId);
    }
    
    /**
     * 添加用户到组
     */
    public void addUserToGroup(String userId, String groupId) {
        userGroups.computeIfAbsent(groupId, k -> new CopyOnWriteArraySet<>()).add(userId);
    }
    
    /**
     * 添加用户角色
     */
    public void addUserRole(String userId, String role) {
        userRoles.computeIfAbsent(role, k -> new CopyOnWriteArraySet<>()).add(userId);
    }
    
    /**
     * 订阅主题
     */
    public void subscribe(String userId, String topic) {
        topicSubscriptions.computeIfAbsent(topic, k -> new CopyOnWriteArraySet<>()).add(userId);
        log.debug("用户 {} 订阅SSE主题 {}", userId, topic);
    }
    
    /**
     * 取消订阅主题
     */
    public void unsubscribe(String userId, String topic) {
        Set<String> subscribers = topicSubscriptions.get(topic);
        if (subscribers != null) {
            subscribers.remove(userId);
        }
        log.debug("用户 {} 取消订阅SSE主题 {}", userId, topic);
    }
}

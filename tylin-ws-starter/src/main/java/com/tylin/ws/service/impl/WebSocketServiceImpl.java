package com.tylin.ws.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.config.WebSocketProperties;
import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * WebSocket服务实现类
 */
@Slf4j
@Service
public class WebSocketServiceImpl implements WebSocketService {
    
    @Autowired
    private WebSocketProperties properties;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    // 用户会话映射：userId -> WebSocketSession
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    // 用户组映射：groupId -> Set<userId>
    private final Map<String, Set<String>> userGroups = new ConcurrentHashMap<>();
    
    // 用户角色映射：role -> Set<userId>
    private final Map<String, Set<String>> userRoles = new ConcurrentHashMap<>();
    
    // 主题订阅映射：topic -> Set<userId>
    private final Map<String, Set<String>> topicSubscriptions = new ConcurrentHashMap<>();
    
    // 用户主题映射：userId -> Set<topic>
    private final Map<String, Set<String>> userTopics = new ConcurrentHashMap<>();
    
    @Override
    public void sendToUser(String userId, WebSocketMessage message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String messageJson = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(messageJson));
                log.debug("发送消息给用户 {}: {}", userId, messageJson);
            } catch (IOException e) {
                log.error("发送消息给用户 {} 失败", userId, e);
                // 发送失败，移除会话
                userSessions.remove(userId);
            }
        } else {
            log.warn("用户 {} 不在线或会话已关闭", userId);
        }
    }
    
    @Override
    public void sendToUserGroup(String groupId, WebSocketMessage message) {
        Set<String> userIds = userGroups.get(groupId);
        if (userIds != null) {
            for (String userId : userIds) {
                sendToUser(userId, message);
            }
        }
    }
    
    @Override
    public void sendToRole(String role, WebSocketMessage message) {
        Set<String> userIds = userRoles.get(role);
        if (userIds != null) {
            for (String userId : userIds) {
                sendToUser(userId, message);
            }
        }
    }
    
    @Override
    public void broadcast(WebSocketMessage message) {
        for (String userId : userSessions.keySet()) {
            sendToUser(userId, message);
        }
    }
    
    @Override
    public void sendPushMessage(PushMessage pushMessage) {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .messageId(pushMessage.getMessageId())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(pushMessage.getContent())
                .data(pushMessage.getData())
                .timestamp(LocalDateTime.now())
                .build();
        
        if (pushMessage.isBroadcast()) {
            broadcast(wsMessage);
        } else {
            // 发送给指定用户
            if (pushMessage.getTargetUserIds() != null) {
                for (String userId : pushMessage.getTargetUserIds()) {
                    sendToUser(userId, wsMessage);
                }
            }
            
            // 发送给指定用户组
            if (pushMessage.getTargetGroupIds() != null) {
                for (String groupId : pushMessage.getTargetGroupIds()) {
                    sendToUserGroup(groupId, wsMessage);
                }
            }
            
            // 发送给指定角色
            if (pushMessage.getTargetRoles() != null) {
                for (String role : pushMessage.getTargetRoles()) {
                    sendToRole(role, wsMessage);
                }
            }
        }
    }
    
    @Override
    public int getOnlineUserCount() {
        return userSessions.size();
    }
    
    @Override
    public Set<String> getOnlineUserIds() {
        return new HashSet<>(userSessions.keySet());
    }
    
    @Override
    public boolean isUserOnline(String userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }
    
    @Override
    public void disconnectUser(String userId) {
        WebSocketSession session = userSessions.remove(userId);
        if (session != null) {
            try {
                session.close();
            } catch (IOException e) {
                log.error("关闭用户 {} 的WebSocket会话失败", userId, e);
            }
        }
        
        // 清理用户相关的映射
        userTopics.remove(userId);
        for (Set<String> userIds : userGroups.values()) {
            userIds.remove(userId);
        }
        for (Set<String> userIds : userRoles.values()) {
            userIds.remove(userId);
        }
        for (Set<String> userIds : topicSubscriptions.values()) {
            userIds.remove(userId);
        }
    }
    
    @Override
    public void subscribe(String userId, String topic) {
        topicSubscriptions.computeIfAbsent(topic, k -> new CopyOnWriteArraySet<>()).add(userId);
        userTopics.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(topic);
        log.debug("用户 {} 订阅主题 {}", userId, topic);
    }
    
    @Override
    public void unsubscribe(String userId, String topic) {
        Set<String> subscribers = topicSubscriptions.get(topic);
        if (subscribers != null) {
            subscribers.remove(userId);
        }
        
        Set<String> topics = userTopics.get(userId);
        if (topics != null) {
            topics.remove(topic);
        }
        log.debug("用户 {} 取消订阅主题 {}", userId, topic);
    }
    
    @Override
    public void sendToTopic(String topic, WebSocketMessage message) {
        Set<String> subscribers = topicSubscriptions.get(topic);
        if (subscribers != null) {
            for (String userId : subscribers) {
                sendToUser(userId, message);
            }
        }
    }
    
    /**
     * 添加用户会话
     */
    public void addUserSession(String userId, WebSocketSession session) {
        userSessions.put(userId, session);
        log.info("用户 {} 建立WebSocket连接", userId);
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
}

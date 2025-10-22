package com.tylin.ws.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.config.WebSocketProperties;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

/**
 * WebSocket服务实现类
 */
@Slf4j
@Service
public class WebSocketServiceImpl implements WebSocketService {
    
    private final WebSocketProperties properties;
    private final ObjectMapper objectMapper;
    
    public WebSocketServiceImpl(WebSocketProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }
    
    // 用户会话映射：userId -> WebSocketSession
    private final Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    // 用户信息映射：userId -> UserInfo
    private final Map<String, UserInfo> userInfos = new ConcurrentHashMap<>();
    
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
                disconnectUser(userId);
            }
        } else {
            log.warn("用户 {} 不在线或会话已关闭", userId);
        }
    }
    
    @Override
    public void sendToUsers(List<String> userIds, WebSocketMessage message) {
        if (userIds != null && !userIds.isEmpty()) {
            for (String userId : userIds) {
                sendToUser(userId, message);
            }
        }
    }
    
    @Override
    public void sendToUserGroup(String groupId, WebSocketMessage message) {
        Set<String> userIds = userGroups.get(groupId);
        if (userIds != null) {
            sendToUsers(new ArrayList<>(userIds), message);
        }
    }
    
    @Override
    public void sendToRole(String role, WebSocketMessage message) {
        Set<String> userIds = userRoles.get(role);
        if (userIds != null) {
            sendToUsers(new ArrayList<>(userIds), message);
        }
    }
    
    @Override
    public void broadcast(WebSocketMessage message) {
        for (String userId : userSessions.keySet()) {
            sendToUser(userId, message);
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
    public List<UserInfo> getOnlineUsers() {
        return userInfos.values().stream()
                .filter(userInfo -> userSessions.containsKey(userInfo.getUserId()))
                .collect(Collectors.toList());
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
        userInfos.remove(userId);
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
        
        log.info("用户 {} 已断开连接", userId);
    }
    
    @Override
    public void subscribe(String userId, String topic) {
        topicSubscriptions.computeIfAbsent(topic, k -> new CopyOnWriteArraySet<>()).add(userId);
        userTopics.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(topic);
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setTopics(userTopics.get(userId));
        }
        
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
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setTopics(userTopics.get(userId));
        }
        
        log.debug("用户 {} 取消订阅主题 {}", userId, topic);
    }
    
    @Override
    public void sendToTopic(String topic, WebSocketMessage message) {
        Set<String> subscribers = topicSubscriptions.get(topic);
        if (subscribers != null) {
            sendToUsers(new ArrayList<>(subscribers), message);
        }
    }
    
    @Override
    public void addUserSession(String userId, String username, Object session) {
        if (session instanceof WebSocketSession) {
            WebSocketSession wsSession = (WebSocketSession) session;
            userSessions.put(userId, wsSession);
            
            // 创建用户信息
            UserInfo userInfo = new UserInfo(userId, username, wsSession.getId(), System.currentTimeMillis());
            userInfo.setGroups(new HashSet<>());
            userInfo.setRoles(new HashSet<>());
            userInfo.setTopics(new HashSet<>());
            userInfos.put(userId, userInfo);
            
            log.info("用户 {} ({}) 建立WebSocket连接", userId, username);
        }
    }
    
    @Override
    public void addUserToGroup(String userId, String groupId) {
        userGroups.computeIfAbsent(groupId, k -> new CopyOnWriteArraySet<>()).add(userId);
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setGroups(userGroups.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(userId))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet()));
        }
        
        log.debug("用户 {} 加入组 {}", userId, groupId);
    }
    
    @Override
    public void addUserRole(String userId, String role) {
        userRoles.computeIfAbsent(role, k -> new CopyOnWriteArraySet<>()).add(userId);
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setRoles(userRoles.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(userId))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet()));
        }
        
        log.debug("用户 {} 添加角色 {}", userId, role);
    }
    
    @Override
    public void removeUserFromGroup(String userId, String groupId) {
        Set<String> groupUsers = userGroups.get(groupId);
        if (groupUsers != null) {
            groupUsers.remove(userId);
        }
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setGroups(userGroups.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(userId))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet()));
        }
        
        log.debug("用户 {} 从组 {} 中移除", userId, groupId);
    }
    
    @Override
    public void removeUserRole(String userId, String role) {
        Set<String> roleUsers = userRoles.get(role);
        if (roleUsers != null) {
            roleUsers.remove(userId);
        }
        
        // 更新用户信息
        UserInfo userInfo = userInfos.get(userId);
        if (userInfo != null) {
            userInfo.setRoles(userRoles.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(userId))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet()));
        }
        
        log.debug("用户 {} 移除角色 {}", userId, role);
    }
    
    @Override
    public UserInfo getUserInfo(String userId) {
        return userInfos.get(userId);
    }
}

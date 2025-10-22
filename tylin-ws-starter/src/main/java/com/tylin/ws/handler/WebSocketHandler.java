package com.tylin.ws.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * WebSocket消息处理器
 */
@Slf4j
@Component
public class WebSocketHandler extends TextWebSocketHandler {
    
    private final WebSocketService webSocketService;
    private final ObjectMapper objectMapper;
    
    public WebSocketHandler(WebSocketService webSocketService, ObjectMapper objectMapper) {
        this.webSocketService = webSocketService;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从session中获取用户ID和用户名
        String userId = extractUserId(session);
        String username = extractUsername(session);
        
        if (userId != null && username != null) {
            webSocketService.addUserSession(userId, username, session);
            
            // 发送连接成功消息
            WebSocketMessage connectMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.CONNECT)
                    .content("WebSocket连接成功")
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, connectMessage);
            
            // 发送在线用户列表
            sendOnlineUsersList(userId);
            
            // 通知其他用户有新用户上线
            notifyUserOnline(userId, username);
            
            log.info("用户 {} ({}) 建立WebSocket连接，会话ID: {}", userId, username, session.getId());
        } else {
            log.warn("无法获取用户ID或用户名，关闭WebSocket连接");
            session.close();
        }
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String userId = extractUserId(session);
        if (userId == null) {
            log.warn("无法获取用户ID，忽略消息");
            return;
        }
        
        try {
            String payload = message.getPayload();
            WebSocketMessage wsMessage = objectMapper.readValue(payload, WebSocketMessage.class);
            
            // 设置发送者ID和时间戳
            wsMessage.setSenderId(userId);
            wsMessage.setSessionId(session.getId());
            wsMessage.setTimestamp(LocalDateTime.now());
            
            log.debug("收到用户 {} 的WebSocket消息: {}", userId, payload);
            
            // 处理不同类型的消息
            switch (wsMessage.getType()) {
                case HEARTBEAT:
                    handleHeartbeat(userId, wsMessage);
                    break;
                case SUBSCRIBE:
                    handleSubscribe(userId, wsMessage);
                    break;
                case UNSUBSCRIBE:
                    handleUnsubscribe(userId, wsMessage);
                    break;
                case MESSAGE:
                    handleChatMessage(userId, wsMessage);
                    break;
                case GET_ONLINE_USERS:
                    handleGetOnlineUsers(userId, wsMessage);
                    break;
                default:
                    log.warn("未知的消息类型: {}", wsMessage.getType());
            }
            
        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            
            // 发送错误响应
            WebSocketMessage errorMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content("消息处理失败: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, errorMessage);
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String userId = extractUserId(session);
        if (userId != null) {
            // 通知其他用户有用户下线
            notifyUserOffline(userId);
            
            webSocketService.disconnectUser(userId);
            log.info("用户 {} 的WebSocket连接已关闭，状态: {}", userId, status);
        }
    }
    
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String userId = extractUserId(session);
        log.error("用户 {} 的WebSocket传输错误", userId, exception);
        
        if (session.isOpen()) {
            session.close();
        }
    }
    
    /**
     * 从WebSocket会话中提取用户ID
     */
    private String extractUserId(WebSocketSession session) {
        // 示例：从查询参数中获取
        String query = session.getUri().getQuery();
        if (query != null && query.contains("userId=")) {
            String[] params = query.split("&");
            for (String param : params) {
                if (param.startsWith("userId=")) {
                    return param.substring("userId=".length());
                }
            }
        }
        
        // 示例：从session属性中获取（如果之前已经设置）
        Object userIdObj = session.getAttributes().get("userId");
        if (userIdObj != null) {
            return userIdObj.toString();
        }
        
        return null;
    }
    
    /**
     * 从WebSocket会话中提取用户名
     */
    private String extractUsername(WebSocketSession session) {
        // 示例：从查询参数中获取
        String query = session.getUri().getQuery();
        if (query != null && query.contains("username=")) {
            String[] params = query.split("&");
            for (String param : params) {
                if (param.startsWith("username=")) {
                    return param.substring("username=".length());
                }
            }
        }
        
        // 示例：从session属性中获取（如果之前已经设置）
        Object usernameObj = session.getAttributes().get("username");
        if (usernameObj != null) {
            return usernameObj.toString();
        }
        
        return "用户" + extractUserId(session); // 默认用户名
    }
    
    /**
     * 处理心跳消息
     */
    private void handleHeartbeat(String userId, WebSocketMessage message) {
        // 发送心跳响应
        WebSocketMessage response = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.HEARTBEAT)
                .content("pong")
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(userId, response);
    }
    
    /**
     * 处理订阅消息
     */
    private void handleSubscribe(String userId, WebSocketMessage message) {
        String topic = message.getContent();
        if (topic != null && !topic.trim().isEmpty()) {
            webSocketService.subscribe(userId, topic.trim());
            
            // 发送订阅成功响应
            WebSocketMessage response = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content("成功订阅主题: " + topic)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, response);
        }
    }
    
    /**
     * 处理取消订阅消息
     */
    private void handleUnsubscribe(String userId, WebSocketMessage message) {
        String topic = message.getContent();
        if (topic != null && !topic.trim().isEmpty()) {
            webSocketService.unsubscribe(userId, topic.trim());
            
            // 发送取消订阅成功响应
            WebSocketMessage response = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content("成功取消订阅主题: " + topic)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, response);
        }
    }
    
    /**
     * 处理聊天消息
     */
    private void handleChatMessage(String userId, WebSocketMessage message) {
        // 1对1 消息
        if (message.getReceiverId() != null) {
            WebSocketMessage chatMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content(message.getContent())
                    .senderId(userId)
                    .receiverId(message.getReceiverId())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(message.getReceiverId(), chatMessage);
            
            // 发送确认消息给发送者
            WebSocketMessage confirmMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content("消息已发送给用户: " + message.getReceiverId())
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, confirmMessage);
            
        } else if (message.getData() != null && message.getData() instanceof List) {
            // 1对多 消息 - 通过 data 字段传递接收者列表
            @SuppressWarnings("unchecked")
            List<String> receiverIds = (List<String>) message.getData();
            
            WebSocketMessage chatMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content(message.getContent())
                    .senderId(userId)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUsers(receiverIds, chatMessage);
            
            // 发送确认消息给发送者
            WebSocketMessage confirmMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content("消息已发送给 " + receiverIds.size() + " 个用户")
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, confirmMessage);
            
        } else {
            // 广播消息
            WebSocketMessage chatMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.MESSAGE)
                    .content(message.getContent())
                    .senderId(userId)
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.broadcast(chatMessage);
        }
    }
    
    /**
     * 处理获取在线用户列表请求
     */
    private void handleGetOnlineUsers(String userId, WebSocketMessage message) {
        sendOnlineUsersList(userId);
    }
    
    /**
     * 发送在线用户列表
     */
    private void sendOnlineUsersList(String userId) {
        List<WebSocketService.UserInfo> onlineUsers = webSocketService.getOnlineUsers();
        
        WebSocketMessage userListMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content("在线用户列表")
                .data(onlineUsers)
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.sendToUser(userId, userListMessage);
    }
    
    /**
     * 通知其他用户有新用户上线
     */
    private void notifyUserOnline(String userId, String username) {
        WebSocketMessage onlineMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(username + " 上线了")
                .senderId("system")
                .timestamp(LocalDateTime.now())
                .build();
        
        // 广播给除自己外的所有用户
        List<String> otherUserIds = webSocketService.getOnlineUserIds().stream()
                .filter(id -> !id.equals(userId))
                .collect(java.util.stream.Collectors.toList());
        
        webSocketService.sendToUsers(otherUserIds, onlineMessage);
    }
    
    /**
     * 通知其他用户有用户下线
     */
    private void notifyUserOffline(String userId) {
        WebSocketService.UserInfo userInfo = webSocketService.getUserInfo(userId);
        String username = userInfo != null ? userInfo.getUsername() : userId;
        
        WebSocketMessage offlineMessage = WebSocketMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content(username + " 下线了")
                .senderId("system")
                .timestamp(LocalDateTime.now())
                .build();
        
        webSocketService.broadcast(offlineMessage);
    }
}

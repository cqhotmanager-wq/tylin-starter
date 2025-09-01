package com.tylin.ws.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.service.impl.WebSocketServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * WebSocket消息处理器
 */
@Slf4j
@Component
public class WebSocketHandler extends TextWebSocketHandler {
    
    @Autowired
    private WebSocketServiceImpl webSocketService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从session中获取用户ID，这里假设通过查询参数传递
        String userId = extractUserId(session);
        if (userId != null) {
            webSocketService.addUserSession(userId, session);
            
            // 发送连接成功消息
            WebSocketMessage connectMessage = WebSocketMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(WebSocketMessage.MessageType.CONNECT)
                    .content("WebSocket连接成功")
                    .timestamp(LocalDateTime.now())
                    .build();
            
            webSocketService.sendToUser(userId, connectMessage);
            
            log.info("用户 {} 建立WebSocket连接，会话ID: {}", userId, session.getId());
        } else {
            log.warn("无法获取用户ID，关闭WebSocket连接");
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
        // 这里可以根据实际需求从session中提取用户ID
        // 例如：从查询参数、请求头、或者通过认证信息获取
        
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
        // 如果有接收者，发送给指定用户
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
        } else {
            // 否则广播给所有用户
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
}

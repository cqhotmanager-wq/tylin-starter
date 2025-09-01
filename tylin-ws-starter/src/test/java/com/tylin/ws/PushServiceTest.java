package com.tylin.ws;

import com.tylin.ws.config.PushServiceProperties;
import com.tylin.ws.config.WebSocketProperties;
import com.tylin.ws.config.SseProperties;
import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.dto.WebSocketMessage;
import com.tylin.ws.dto.SseMessage;
import com.tylin.ws.service.WebSocketService;
import com.tylin.ws.service.SseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 推送服务测试类
 */
@SpringBootTest
@TestPropertySource(properties = {
    "tylin.ws.enabled=true",
    "tylin.ws.websocket.enabled=true",
    "tylin.ws.sse.enabled=true"
})
public class PushServiceTest {
    
    @Autowired
    private PushServiceProperties pushServiceProperties;
    
    @Autowired
    private WebSocketProperties webSocketProperties;
    
    @Autowired
    private SseProperties sseProperties;
    
    @Autowired
    private WebSocketService webSocketService;
    
    @Autowired
    private SseService sseService;
    
    @Test
    public void testConfigurationProperties() {
        // 测试主配置
        assertTrue(pushServiceProperties.isEnabled());
        assertTrue(pushServiceProperties.getWebsocket().isEnabled());
        assertTrue(pushServiceProperties.getSse().isEnabled());
        
        // 测试WebSocket配置
        assertEquals("/ws", webSocketProperties.getEndpoint());
        assertEquals(30000, webSocketProperties.getHeartbeatInterval());
        assertEquals(60000, webSocketProperties.getConnectionTimeout());
        
        // 测试SSE配置
        assertEquals("/sse", sseProperties.getEndpoint());
        assertEquals(300000, sseProperties.getConnectionTimeout());
        assertEquals(30000, sseProperties.getHeartbeatInterval());
    }
    
    @Test
    public void testWebSocketService() {
        // 测试在线用户统计
        assertEquals(0, webSocketService.getOnlineUserCount());
        assertTrue(webSocketService.getOnlineUserIds().isEmpty());
        
        // 测试用户在线状态
        assertFalse(webSocketService.isUserOnline("testUser"));
    }
    
    @Test
    public void testSseService() {
        // 测试在线用户统计
        assertEquals(0, sseService.getOnlineUserCount());
        assertTrue(sseService.getOnlineUserIds().isEmpty());
        
        // 测试用户在线状态
        assertFalse(sseService.isUserOnline("testUser"));
    }
    
    @Test
    public void testPushMessageBuilder() {
        PushMessage pushMessage = PushMessage.builder()
                .messageId("test-123")
                .type("notification")
                .title("测试标题")
                .content("测试内容")
                .broadcast(false)
                .priority(PushMessage.MessagePriority.HIGH)
                .build();
        
        assertEquals("test-123", pushMessage.getMessageId());
        assertEquals("notification", pushMessage.getType());
        assertEquals("测试标题", pushMessage.getTitle());
        assertEquals("测试内容", pushMessage.getContent());
        assertFalse(pushMessage.isBroadcast());
        assertEquals(PushMessage.MessagePriority.HIGH, pushMessage.getPriority());
    }
    
    @Test
    public void testWebSocketMessageBuilder() {
        WebSocketMessage wsMessage = WebSocketMessage.builder()
                .messageId("ws-123")
                .type(WebSocketMessage.MessageType.MESSAGE)
                .content("WebSocket测试消息")
                .senderId("sender")
                .receiverId("receiver")
                .build();
        
        assertEquals("ws-123", wsMessage.getMessageId());
        assertEquals(WebSocketMessage.MessageType.MESSAGE, wsMessage.getType());
        assertEquals("WebSocket测试消息", wsMessage.getContent());
        assertEquals("sender", wsMessage.getSenderId());
        assertEquals("receiver", wsMessage.getReceiverId());
    }
    
    @Test
    public void testSseMessageBuilder() {
        SseMessage sseMessage = SseMessage.builder()
                .messageId("sse-123")
                .event("test-event")
                .data("SSE测试数据")
                .senderId("sender")
                .build();
        
        assertEquals("sse-123", sseMessage.getMessageId());
        assertEquals("test-event", sseMessage.getEvent());
        assertEquals("SSE测试数据", sseMessage.getData());
        assertEquals("sender", sseMessage.getSenderId());
    }
    
    @Test
    public void testMessageEnums() {
        // 测试消息优先级枚举
        assertNotNull(PushMessage.MessagePriority.valueOf("HIGH"));
        assertNotNull(PushMessage.MessagePriority.valueOf("NORMAL"));
        assertNotNull(PushMessage.MessagePriority.valueOf("LOW"));
        assertNotNull(PushMessage.MessagePriority.valueOf("URGENT"));
        
        // 测试消息状态枚举
        assertNotNull(PushMessage.MessageStatus.valueOf("PENDING"));
        assertNotNull(PushMessage.MessageStatus.valueOf("SENT"));
        assertNotNull(PushMessage.MessageStatus.valueOf("DELIVERED"));
        assertNotNull(PushMessage.MessageStatus.valueOf("READ"));
        assertNotNull(PushMessage.MessageStatus.valueOf("FAILED"));
        
        // 测试WebSocket消息类型枚举
        assertNotNull(WebSocketMessage.MessageType.valueOf("CONNECT"));
        assertNotNull(WebSocketMessage.MessageType.valueOf("DISCONNECT"));
        assertNotNull(WebSocketMessage.MessageType.valueOf("MESSAGE"));
        assertNotNull(WebSocketMessage.MessageType.valueOf("HEARTBEAT"));
        assertNotNull(WebSocketMessage.MessageType.valueOf("SUBSCRIBE"));
        assertNotNull(WebSocketMessage.MessageType.valueOf("UNSUBSCRIBE"));
    }
}

package com.chunyuw.sse.controller;

import com.chunyuw.sse.config.SseProperties;
import com.chunyuw.sse.dto.SseMessage;
import com.chunyuw.sse.service.SseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * SSE控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/sse")
@ConditionalOnProperty(prefix = "app.sse", name = "enabled", havingValue = "true")
public class SseController {

    private final SseService sseService;
    private final SseProperties properties;

    public SseController(SseService sseService, SseProperties properties) {
        this.sseService = sseService;
        this.properties = properties;
    }

    /**
     * 建立SSE连接
     */
    @GetMapping(value = "/connect", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connect(@RequestParam String userId) {
        log.info("用户 {} 请求建立SSE连接", userId);
        return sseService.createConnection(userId);
    }

    /**
     * 发送消息给指定用户
     */
    @PostMapping("/send/user")
    public String sendToUser(@RequestParam String userId, @RequestParam String message) {
        try {
            sseService.sendToUser(userId, createSseMessage(message));
            return "消息发送成功";
        } catch (Exception e) {
            log.error("发送消息给用户 {} 失败", userId, e);
            return "消息发送失败: " + e.getMessage();
        }
    }

    /**
     * 发送消息给指定用户组
     */
    @PostMapping("/send/group")
    public String sendToGroup(@RequestParam String groupId, @RequestParam String message) {
        try {
            sseService.sendToUserGroup(groupId, createSseMessage(message));
            return "消息发送成功";
        } catch (Exception e) {
            log.error("发送消息给用户组 {} 失败", groupId, e);
            return "消息发送失败: " + e.getMessage();
        }
    }

    /**
     * 发送消息给指定角色
     */
    @PostMapping("/send/role")
    public String sendToRole(@RequestParam String role, @RequestParam String message) {
        try {
            sseService.sendToRole(role, createSseMessage(message));
            return "消息发送成功";
        } catch (Exception e) {
            log.error("发送消息给角色 {} 失败", role, e);
            return "消息发送失败: " + e.getMessage();
        }
    }

    /**
     * 广播消息
     */
    @PostMapping("/broadcast")
    public String broadcast(@RequestParam String message) {
        try {
            sseService.broadcast(createSseMessage(message));
            return "广播消息发送成功";
        } catch (Exception e) {
            log.error("广播消息失败", e);
            return "广播消息失败: " + e.getMessage();
        }
    }

    /**
     * 获取在线用户数量
     */
    @GetMapping("/stats/online-count")
    public int getOnlineUserCount() {
        return sseService.getOnlineUserCount();
    }

    /**
     * 获取在线用户列表
     */
    @GetMapping("/stats/online-users")
    public Object getOnlineUsers() {
        return sseService.getOnlineUserIds();
    }

    /**
     * 检查用户是否在线
     */
    @GetMapping("/stats/user-online")
    public boolean isUserOnline(@RequestParam String userId) {
        return sseService.isUserOnline(userId);
    }

    /**
     * 断开用户连接
     */
    @PostMapping("/disconnect")
    public String disconnectUser(@RequestParam String userId) {
        try {
            sseService.disconnectUser(userId);
            return "用户连接已断开";
        } catch (Exception e) {
            log.error("断开用户 {} 连接失败", userId, e);
            return "断开连接失败: " + e.getMessage();
        }
    }

    /**
     * 发送心跳消息
     */
    @PostMapping("/heartbeat")
    public String sendHeartbeat(@RequestParam String userId) {
        try {
            sseService.sendHeartbeat(userId);
            return "心跳消息发送成功";
        } catch (Exception e) {
            log.error("发送心跳消息给用户 {} 失败", userId, e);
            return "心跳消息发送失败: " + e.getMessage();
        }
    }

    /**
     * 创建SSE消息
     */
    private SseMessage createSseMessage(String content) {
        return SseMessage.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .event("message")
                .data(content)
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }
}

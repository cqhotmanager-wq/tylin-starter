package com.tylin.ws.controller;

import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.service.SseService;
import com.tylin.ws.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 推送服务控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/push")
@ConditionalOnProperty(prefix = "app.ws", name = "enabled", havingValue = "true")
public class PushController {
    
    @Autowired
    private WebSocketService webSocketService;
    
    @Autowired
    private SseService sseService;
    
    /**
     * 发送推送消息
     */
    @PostMapping("/send")
    public String sendPushMessage(@RequestBody PushMessage pushMessage) {
        try {
            // 设置消息ID和创建时间
            if (pushMessage.getMessageId() == null) {
                pushMessage.setMessageId(UUID.randomUUID().toString());
            }
            if (pushMessage.getCreateTime() == null) {
                pushMessage.setCreateTime(LocalDateTime.now());
            }
            
            log.info("发送推送消息: {}", pushMessage);
            
            // 通过WebSocket发送
            webSocketService.sendPushMessage(pushMessage);
            
            // 通过SSE发送
            sseService.sendPushMessage(pushMessage);
            
            return "推送消息发送成功";
        } catch (Exception e) {
            log.error("发送推送消息失败", e);
            return "推送消息发送失败: " + e.getMessage();
        }
    }
    
    /**
     * 发送消息给指定用户
     */
    @PostMapping("/send/user")
    public String sendToUser(@RequestParam String userId, 
                           @RequestParam String title,
                           @RequestParam String content,
                           @RequestParam(required = false) String type) {
        try {
            PushMessage pushMessage = PushMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(type != null ? type : "notification")
                    .title(title)
                    .content(content)
                    .targetUserIds(new String[]{userId})
                    .createTime(LocalDateTime.now())
                    .build();
            
            webSocketService.sendPushMessage(pushMessage);
            sseService.sendPushMessage(pushMessage);
            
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
    public String sendToGroup(@RequestParam String groupId,
                            @RequestParam String title,
                            @RequestParam String content,
                            @RequestParam(required = false) String type) {
        try {
            PushMessage pushMessage = PushMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(type != null ? type : "notification")
                    .title(title)
                    .content(content)
                    .targetGroupIds(new String[]{groupId})
                    .createTime(LocalDateTime.now())
                    .build();
            
            webSocketService.sendPushMessage(pushMessage);
            sseService.sendPushMessage(pushMessage);
            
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
    public String sendToRole(@RequestParam String role,
                           @RequestParam String title,
                           @RequestParam String content,
                           @RequestParam(required = false) String type) {
        try {
            PushMessage pushMessage = PushMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(type != null ? type : "notification")
                    .title(title)
                    .content(content)
                    .targetRoles(new String[]{role})
                    .createTime(LocalDateTime.now())
                    .build();
            
            webSocketService.sendPushMessage(pushMessage);
            sseService.sendPushMessage(pushMessage);
            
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
    public String broadcast(@RequestParam String title,
                          @RequestParam String content,
                          @RequestParam(required = false) String type) {
        try {
            PushMessage pushMessage = PushMessage.builder()
                    .messageId(UUID.randomUUID().toString())
                    .type(type != null ? type : "notification")
                    .title(title)
                    .content(content)
                    .broadcast(true)
                    .createTime(LocalDateTime.now())
                    .build();
            
            webSocketService.sendPushMessage(pushMessage);
            sseService.sendPushMessage(pushMessage);
            
            return "广播消息发送成功";
        } catch (Exception e) {
            log.error("广播消息失败", e);
            return "广播消息失败: " + e.getMessage();
        }
    }
    
    /**
     * 获取在线用户统计信息
     */
    @GetMapping("/stats")
    public Object getStats() {
        return new Object() {
            public final int websocketOnlineCount = webSocketService.getOnlineUserCount();
            public final int sseOnlineCount = sseService.getOnlineUserCount();
            public final int totalOnlineCount = websocketOnlineCount + sseOnlineCount;
        };
    }
}

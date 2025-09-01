package com.tylin.ws.service;

import com.tylin.ws.dto.PushMessage;
import com.tylin.ws.dto.WebSocketMessage;

import java.util.List;
import java.util.Set;

/**
 * WebSocket服务接口
 */
public interface WebSocketService {
    
    /**
     * 发送消息给指定用户
     */
    void sendToUser(String userId, WebSocketMessage message);
    
    /**
     * 发送消息给指定用户组
     */
    void sendToUserGroup(String groupId, WebSocketMessage message);
    
    /**
     * 发送消息给指定角色
     */
    void sendToRole(String role, WebSocketMessage message);
    
    /**
     * 广播消息给所有在线用户
     */
    void broadcast(WebSocketMessage message);
    
    /**
     * 发送推送消息
     */
    void sendPushMessage(PushMessage pushMessage);
    
    /**
     * 获取在线用户数量
     */
    int getOnlineUserCount();
    
    /**
     * 获取在线用户ID列表
     */
    Set<String> getOnlineUserIds();
    
    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(String userId);
    
    /**
     * 断开指定用户的连接
     */
    void disconnectUser(String userId);
    
    /**
     * 订阅主题
     */
    void subscribe(String userId, String topic);
    
    /**
     * 取消订阅主题
     */
    void unsubscribe(String userId, String topic);
    
    /**
     * 发送消息到指定主题
     */
    void sendToTopic(String topic, WebSocketMessage message);
}

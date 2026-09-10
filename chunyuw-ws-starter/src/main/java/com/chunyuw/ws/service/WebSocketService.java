package com.chunyuw.ws.service;

import com.chunyuw.ws.dto.WebSocketMessage;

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
     * 发送消息给多个用户
     */
    void sendToUsers(List<String> userIds, WebSocketMessage message);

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
     * 获取在线用户数量
     */
    int getOnlineUserCount();

    /**
     * 获取在线用户ID列表
     */
    Set<String> getOnlineUserIds();

    /**
     * 获取在线用户详细信息列表
     */
    List<UserInfo> getOnlineUsers();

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

    /**
     * 添加用户会话
     */
    void addUserSession(String userId, String username, Object session);

    /**
     * 添加用户到组
     */
    void addUserToGroup(String userId, String groupId);

    /**
     * 添加用户角色
     */
    void addUserRole(String userId, String role);

    /**
     * 从组中移除用户
     */
    void removeUserFromGroup(String userId, String groupId);

    /**
     * 移除用户角色
     */
    void removeUserRole(String userId, String role);

    /**
     * 获取用户信息
     */
    UserInfo getUserInfo(String userId);

    /**
     * 用户信息类
     */
    class UserInfo {
        private String userId;
        private String username;
        private String sessionId;
        private long connectTime;
        private Set<String> groups;
        private Set<String> roles;
        private Set<String> topics;

        // 构造函数
        public UserInfo(String userId, String username, String sessionId, long connectTime) {
            this.userId = userId;
            this.username = username;
            this.sessionId = sessionId;
            this.connectTime = connectTime;
        }

        // Getters and Setters
        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public long getConnectTime() {
            return connectTime;
        }

        public void setConnectTime(long connectTime) {
            this.connectTime = connectTime;
        }

        public Set<String> getGroups() {
            return groups;
        }

        public void setGroups(Set<String> groups) {
            this.groups = groups;
        }

        public Set<String> getRoles() {
            return roles;
        }

        public void setRoles(Set<String> roles) {
            this.roles = roles;
        }

        public Set<String> getTopics() {
            return topics;
        }

        public void setTopics(Set<String> topics) {
            this.topics = topics;
        }
    }
}

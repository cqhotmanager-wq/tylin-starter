/**
 * WebSocket 前端使用示例
 * 演示如何使用 WebSocket 进行 1对1 和 1对多 消息转发
 */

class WebSocketClient {
    constructor(wsUrl, userId, username) {
        this.wsUrl = wsUrl;
        this.userId = userId;
        this.username = username;
        this.ws = null;
        this.messageHandlers = new Map();
    }
    
    /**
     * 连接 WebSocket
     */
    connect() {
        const url = `${this.wsUrl}?userId=${this.userId}&username=${this.username}`;
        this.ws = new WebSocket(url);
        
        this.ws.onopen = (event) => {
            console.log('WebSocket 连接已建立');
            this.onConnect(event);
        };
        
        this.ws.onmessage = (event) => {
            const message = JSON.parse(event.data);
            console.log('收到消息:', message);
            this.handleMessage(message);
        };
        
        this.ws.onclose = (event) => {
            console.log('WebSocket 连接已关闭');
            this.onDisconnect(event);
        };
        
        this.ws.onerror = (event) => {
            console.error('WebSocket 错误:', event);
            this.onError(event);
        };
    }
    
    /**
     * 发送消息
     */
    sendMessage(message) {
        if (this.ws && this.ws.readyState === WebSocket.OPEN) {
            this.ws.send(JSON.stringify(message));
        } else {
            console.error('WebSocket 未连接');
        }
    }
    
    /**
     * 发送 1对1 消息
     */
    sendToOneMessage(receiverId, content) {
        const message = {
            messageId: this.generateMessageId(),
            type: 'MESSAGE',
            content: content,
            receiverId: receiverId,
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log(`发送 1对1 消息给 ${receiverId}:`, content);
    }
    
    /**
     * 发送 1对多 消息
     */
    sendToManyMessage(receiverIds, content) {
        const message = {
            messageId: this.generateMessageId(),
            type: 'MESSAGE',
            content: content,
            data: receiverIds,
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log(`发送 1对多 消息给 ${receiverIds.length} 个用户:`, content);
    }
    
    /**
     * 发送广播消息
     */
    sendBroadcastMessage(content) {
        const message = {
            messageId: this.generateMessageId(),
            type: 'MESSAGE',
            content: content,
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log('发送广播消息:', content);
    }
    
    /**
     * 获取在线用户列表
     */
    getOnlineUsers() {
        const message = {
            messageId: this.generateMessageId(),
            type: 'GET_ONLINE_USERS',
            content: '获取在线用户列表',
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log('请求在线用户列表');
    }
    
    /**
     * 发送心跳
     */
    sendHeartbeat() {
        const message = {
            messageId: this.generateMessageId(),
            type: 'HEARTBEAT',
            content: 'ping',
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
    }
    
    /**
     * 订阅主题
     */
    subscribe(topic) {
        const message = {
            messageId: this.generateMessageId(),
            type: 'SUBSCRIBE',
            content: topic,
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log(`订阅主题: ${topic}`);
    }
    
    /**
     * 取消订阅主题
     */
    unsubscribe(topic) {
        const message = {
            messageId: this.generateMessageId(),
            type: 'UNSUBSCRIBE',
            content: topic,
            timestamp: new Date().toISOString()
        };
        
        this.sendMessage(message);
        console.log(`取消订阅主题: ${topic}`);
    }
    
    /**
     * 处理收到的消息
     */
    handleMessage(message) {
        switch (message.type) {
            case 'CONNECT':
                console.log('连接成功:', message.content);
                break;
            case 'MESSAGE':
                this.handleChatMessage(message);
                break;
            case 'HEARTBEAT':
                console.log('收到心跳响应:', message.content);
                break;
            default:
                console.log('收到未知类型消息:', message);
        }
    }
    
    /**
     * 处理聊天消息
     */
    handleChatMessage(message) {
        if (message.data && Array.isArray(message.data)) {
            // 在线用户列表
            console.log('在线用户列表:', message.data);
            this.displayOnlineUsers(message.data);
        } else if (message.senderId === 'system') {
            // 系统消息
            console.log('系统消息:', message.content);
            this.displaySystemMessage(message.content);
        } else {
            // 普通聊天消息
            console.log(`收到来自 ${message.senderId} 的消息:`, message.content);
            this.displayChatMessage(message);
        }
    }
    
    /**
     * 显示在线用户列表
     */
    displayOnlineUsers(users) {
        const userListElement = document.getElementById('onlineUsers');
        if (userListElement) {
            userListElement.innerHTML = users.map(user => 
                `<div class="user-item">
                    <span class="user-id">${user.userId}</span>
                    <span class="username">${user.username}</span>
                    <span class="connect-time">${new Date(user.connectTime).toLocaleString()}</span>
                </div>`
            ).join('');
        }
    }
    
    /**
     * 显示系统消息
     */
    displaySystemMessage(content) {
        const messagesElement = document.getElementById('messages');
        if (messagesElement) {
            const messageElement = document.createElement('div');
            messageElement.className = 'message system-message';
            messageElement.textContent = content;
            messagesElement.appendChild(messageElement);
            messagesElement.scrollTop = messagesElement.scrollHeight;
        }
    }
    
    /**
     * 显示聊天消息
     */
    displayChatMessage(message) {
        const messagesElement = document.getElementById('messages');
        if (messagesElement) {
            const messageElement = document.createElement('div');
            messageElement.className = 'message chat-message';
            messageElement.innerHTML = `
                <div class="message-header">
                    <span class="sender">${message.senderId}</span>
                    <span class="timestamp">${new Date(message.timestamp).toLocaleString()}</span>
                </div>
                <div class="message-content">${message.content}</div>
            `;
            messagesElement.appendChild(messageElement);
            messagesElement.scrollTop = messagesElement.scrollHeight;
        }
    }
    
    /**
     * 生成消息ID
     */
    generateMessageId() {
        return 'msg_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
    }
    
    /**
     * 连接成功回调
     */
    onConnect(event) {
        console.log('WebSocket 连接成功');
        // 可以在这里添加连接成功后的逻辑
    }
    
    /**
     * 连接断开回调
     */
    onDisconnect(event) {
        console.log('WebSocket 连接断开');
        // 可以在这里添加重连逻辑
    }
    
    /**
     * 错误回调
     */
    onError(event) {
        console.error('WebSocket 发生错误');
        // 可以在这里添加错误处理逻辑
    }
    
    /**
     * 关闭连接
     */
    close() {
        if (this.ws) {
            this.ws.close();
        }
    }
}

// 使用示例
document.addEventListener('DOMContentLoaded', function() {
    // 创建 WebSocket 客户端
    const wsClient = new WebSocketClient('ws://localhost:8080/ws', 'user001', '张三');
    
    // 连接 WebSocket
    wsClient.connect();
    
    // 绑定按钮事件
    document.getElementById('connectBtn').addEventListener('click', () => {
        wsClient.connect();
    });
    
    document.getElementById('disconnectBtn').addEventListener('click', () => {
        wsClient.close();
    });
    
    document.getElementById('getUsersBtn').addEventListener('click', () => {
        wsClient.getOnlineUsers();
    });
    
    document.getElementById('heartbeatBtn').addEventListener('click', () => {
        wsClient.sendHeartbeat();
    });
    
    document.getElementById('sendToOneBtn').addEventListener('click', () => {
        const receiverId = document.getElementById('receiverId').value;
        const content = document.getElementById('messageContent').value;
        if (receiverId && content) {
            wsClient.sendToOneMessage(receiverId, content);
        }
    });
    
    document.getElementById('sendToManyBtn').addEventListener('click', () => {
        const receiverIds = document.getElementById('receiverIds').value.split(',');
        const content = document.getElementById('messageContent').value;
        if (receiverIds.length > 0 && content) {
            wsClient.sendToManyMessage(receiverIds, content);
        }
    });
    
    document.getElementById('sendBroadcastBtn').addEventListener('click', () => {
        const content = document.getElementById('messageContent').value;
        if (content) {
            wsClient.sendBroadcastMessage(content);
        }
    });
    
    document.getElementById('subscribeBtn').addEventListener('click', () => {
        const topic = document.getElementById('topic').value;
        if (topic) {
            wsClient.subscribe(topic);
        }
    });
    
    document.getElementById('unsubscribeBtn').addEventListener('click', () => {
        const topic = document.getElementById('topic').value;
        if (topic) {
            wsClient.unsubscribe(topic);
        }
    });
    
    // 定期发送心跳
    setInterval(() => {
        if (wsClient.ws && wsClient.ws.readyState === WebSocket.OPEN) {
            wsClient.sendHeartbeat();
        }
    }, 30000); // 每30秒发送一次心跳
});

// HTML 示例
const htmlExample = `
<!DOCTYPE html>
<html>
<head>
    <title>WebSocket 示例</title>
    <style>
        .container { max-width: 800px; margin: 0 auto; padding: 20px; }
        .section { margin: 20px 0; padding: 15px; border: 1px solid #ddd; border-radius: 5px; }
        .button { padding: 8px 16px; margin: 5px; background: #007bff; color: white; border: none; border-radius: 3px; cursor: pointer; }
        .button:hover { background: #0056b3; }
        .input { padding: 8px; margin: 5px; border: 1px solid #ddd; border-radius: 3px; }
        .messages { height: 300px; overflow-y: auto; border: 1px solid #ddd; padding: 10px; }
        .message { margin: 10px 0; padding: 10px; border-radius: 5px; }
        .system-message { background: #f8f9fa; color: #6c757d; }
        .chat-message { background: #e3f2fd; }
        .user-item { padding: 5px; border-bottom: 1px solid #eee; }
        .user-id { font-weight: bold; margin-right: 10px; }
        .username { color: #007bff; margin-right: 10px; }
        .connect-time { color: #6c757d; font-size: 0.9em; }
    </style>
</head>
<body>
    <div class="container">
        <h1>WebSocket 示例</h1>
        
        <div class="section">
            <h3>连接控制</h3>
            <button id="connectBtn" class="button">连接</button>
            <button id="disconnectBtn" class="button">断开</button>
            <button id="getUsersBtn" class="button">获取在线用户</button>
            <button id="heartbeatBtn" class="button">发送心跳</button>
        </div>
        
        <div class="section">
            <h3>消息发送</h3>
            <div>
                <input id="receiverId" class="input" placeholder="接收者ID (1对1)">
                <input id="receiverIds" class="input" placeholder="接收者ID列表，用逗号分隔 (1对多)">
                <input id="messageContent" class="input" placeholder="消息内容">
            </div>
            <div>
                <button id="sendToOneBtn" class="button">发送 1对1 消息</button>
                <button id="sendToManyBtn" class="button">发送 1对多 消息</button>
                <button id="sendBroadcastBtn" class="button">发送广播消息</button>
            </div>
        </div>
        
        <div class="section">
            <h3>主题订阅</h3>
            <div>
                <input id="topic" class="input" placeholder="主题名称">
                <button id="subscribeBtn" class="button">订阅</button>
                <button id="unsubscribeBtn" class="button">取消订阅</button>
            </div>
        </div>
        
        <div class="section">
            <h3>在线用户列表</h3>
            <div id="onlineUsers"></div>
        </div>
        
        <div class="section">
            <h3>消息记录</h3>
            <div id="messages" class="messages"></div>
        </div>
    </div>
    
    <script src="websocket-client.js"></script>
</body>
</html>
`;

console.log('WebSocket 前端示例代码已准备就绪');
console.log('HTML 示例:', htmlExample);

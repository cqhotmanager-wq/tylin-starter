package com.chunyuw.mqtt.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MQTT 客户端配置属性。
 *
 * @author reagan
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "app.mqtt")
public class MqttProperties {
    private boolean enabled;
    private String host = "localhost";
    private int port = 1883;
    private String clientId = "chunyuw-mqtt-client";
    private String username;
    private String password;
    private boolean tls;
    private long connectTimeoutSeconds = 10;
    private boolean automaticReconnect = true;
    private long reconnectDelaySeconds = 1;
    private boolean stopOnHandlerError;



    /**
     * 校验基础连接参数。
     */
    public void validate() {
        if (host == null || host.isBlank()) throw new IllegalArgumentException("app.mqtt.host 不能为空");
        if (port < 1 || port > 65535) throw new IllegalArgumentException("app.mqtt.port 超出范围");
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("app.mqtt.client-id 不能为空");
        if (connectTimeoutSeconds <= 0 || reconnectDelaySeconds < 0)
            throw new IllegalArgumentException("MQTT 超时及重连参数非法");
    }
}

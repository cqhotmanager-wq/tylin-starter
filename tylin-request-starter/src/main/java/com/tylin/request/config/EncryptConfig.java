package com.tylin.request.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 加密配置类
 * 
 * @author reagan
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.encrypt")
public class EncryptConfig {
    
    /**
     * AES加密密钥
     * Base64编码的256位密钥
     */
    private String key;
    
    /**
     * 是否启用加密传输
     * 默认为true
     */
    private boolean enabled = true;
    
    /**
     * 是否验证签名
     * 默认为true
     */
    private boolean verifySignature = true;
    
    /**
     * 是否验证时间戳
     * 默认为true
     */
    private boolean verifyTimestamp = true;
    
    /**
     * 时间戳有效期（毫秒）
     * 默认为5分钟
     */
    private long timestampValidPeriod = 300000L;
    
    /**
     * 签名密钥
     * 用于生成和验证签名
     */
    private String signatureKey;
}

package com.tylin.request.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 防重复提交配置
 * 
 * @author tylin
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "app.duplicate-submit")
public class DuplicateSubmitConfig {
    
    /**
     * 是否启用防重复提交
     */
    private boolean enabled = true;
    
    /**
     * 默认的重复提交检查时间窗口（秒）
     */
    private long defaultExpireTime = 10L;
    
    /**
     * 最大请求体大小（字节），超过此大小将抛出异常
     * 默认 10MB
     */
    private int maxBodySize = 10 * 1024 * 1024;
    
    /**
     * 存储键前缀
     */
    private String keyPrefix = "duplicate:submit:";
    
    /**
     * 是否包含用户信息到指纹中
     */
    private boolean includeUserInfo = false;
    
    /**
     * 用户ID获取方式（header名称或参数名）
     */
    private String userIdHeader = "X-User-Id";
    
    /**
     * 是否只检查 POST、PUT、DELETE 等写操作
     */
    private boolean onlyCheckWriteMethods = true;
    
    /**
     * 需要检查的HTTP方法（当 onlyCheckWriteMethods 为 false 时有效）
     */
    private String[] checkMethods = {"POST", "PUT", "DELETE", "PATCH"};
    
    /**
     * 排除的路径（支持通配符）
     */
    private String[] excludePaths = {};
    
    /**
     * 包含的路径（支持通配符），为空时表示检查所有路径
     */
    private String[] includePaths = {};
}


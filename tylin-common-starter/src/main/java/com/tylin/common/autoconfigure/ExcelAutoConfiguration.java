package com.tylin.common.autoconfigure;

import com.tylin.common.config.ExcelProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Excel 自动配置
 * 
 * @author tylin
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(ExcelProperties.class)
@ConditionalOnProperty(prefix = "app.excel", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ExcelAutoConfiguration {
    
    // Excel 相关 Bean 的自动配置
    // 这里可以添加 Excel 相关的 Bean 配置
    
}

package com.tylin.data.config;

import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.audit.ConsoleMessageCollector;
import com.mybatisflex.core.audit.MessageCollector;
import com.tylin.data.sharding.interceptor.FluxShardingInterceptor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * MyBatis-Flex 数据源配置类
 * <p>
 * 配置 MyBatis-Flex 相关功能，包括：
 * - Mapper 扫描
 * - 审计功能（可选）
 * <p>
 * MyBatis-Flex 内置分页支持，无需手动配置分页插件
 * 分页功能通过 FlexPage 和 FlexPageRequest 使用
 * 
 * @author reagan
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.datasource", name = "url")
@MapperScan(basePackages = "${mybatis-flex.mapper-packages:com.tylin.mapper}")
@Slf4j
public class DataSourceConfig {

    /**
     * 审计消息收集器配置（可选）
     * <p>
     * 用于记录 SQL 执行日志，默认使用控制台输出
     * 
     * @return 消息收集器实例
     */
    @Bean
    public MessageCollector messageCollector() {
        return new ConsoleMessageCollector();
    }

    @Autowired(required = false)
    private List<SqlSessionFactory> sqlSessionFactories;

    @Autowired(required = false)
    private FluxShardingInterceptor fluxShardingInterceptor;

    /**
     * 启用审计功能（可选）
     * <p>
     * 在应用启动时自动配置审计功能，用于记录 SQL 执行日志
     * 可通过配置关闭：mybatis-flex.audit-enable=false
     */
    @PostConstruct
    public void enableAudit() {
        AuditManager.setAuditEnable(true);
        AuditManager.setMessageCollector(messageCollector());
        log.debug("MyBatis-Flex 审计功能已启用");
    }

    /**
     * 注册分片拦截器到所有 SqlSessionFactory
     */
    @PostConstruct
    @ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
    public void registerShardingInterceptor() {
        if (sqlSessionFactories == null || fluxShardingInterceptor == null) {
            return;
        }

        for (SqlSessionFactory sqlSessionFactory : sqlSessionFactories) {
            org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
            if (!configuration.getInterceptors().contains(fluxShardingInterceptor)) {
                configuration.addInterceptor(fluxShardingInterceptor);
                log.info("分片拦截器已注册到 SqlSessionFactory");
            }
        }
    }
}

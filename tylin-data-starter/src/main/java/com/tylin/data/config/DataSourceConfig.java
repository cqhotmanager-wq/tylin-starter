package com.tylin.data.config;

import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.audit.ConsoleMessageCollector;
import com.mybatisflex.core.audit.MessageCollector;
import com.tylin.data.sharding.interceptor.FluxShardingInterceptor;
import com.tylin.data.sharding.router.FluxTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.stream.Collectors;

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
@MapperScan(basePackages = "${mybatis-flex.mapper-packages:com.tylin.data.**.mapper}")
@ComponentScan(basePackages = "com.tylin.data")
@Slf4j
public class DataSourceConfig implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private FluxTableRouter fluxTableRouter;

    public FluxShardingInterceptor getShardingInterceptor() {
        return new FluxShardingInterceptor(fluxTableRouter);
    }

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

    /**
     * 启用审计功能（可选）
     * <p>
     * 在应用启动时自动配置审计功能，用于记录 SQL 执行日志
     * 可通过配置关闭：mybatis-flex.audit-enable=false
     * 使用 ApplicationListener 延迟初始化，避免循环依赖
     */
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 延迟初始化审计功能，避免循环依赖
        ApplicationContext context = event.getApplicationContext();
        try {
            MessageCollector collector = context.getBean(MessageCollector.class);
            AuditManager.setAuditEnable(true);
            AuditManager.setMessageCollector(collector);
            log.info("MyBatis-Flex 审计功能已启用");
        } catch (BeansException e) {
            // 如果 MessageCollector 不存在，使用默认的
            AuditManager.setAuditEnable(true);
            AuditManager.setMessageCollector(new ConsoleMessageCollector());
            log.debug("MyBatis-Flex 审计功能已启用（使用默认收集器）");
        }
        
        // 注册分片拦截器（如果启用）
        registerShardingInterceptor(context);
    }
    
    /**
     * 注册分片拦截器到所有 SqlSessionFactory
     * 使用 ApplicationListener 延迟注册，避免循环依赖
     */
    private void registerShardingInterceptor(ApplicationContext context) {
        // 检查是否启用了分片功能
        String enabled = context.getEnvironment().getProperty("app.sharding.enabled", "false");
        if (!Boolean.parseBoolean(enabled)) {
            log.debug("分片功能未启用 (app.sharding.enabled={})，跳过分片拦截器注册", enabled);
            return;
        }
        
        log.info("开始注册分片拦截器，app.sharding.enabled={}", enabled);
        
        // 延迟获取 Bean，避免循环依赖
        try {
            List<SqlSessionFactory> sqlSessionFactories = context.getBeansOfType(SqlSessionFactory.class)
                    .values()
                    .stream()
                    .collect(Collectors.toList());
            
            if (sqlSessionFactories.isEmpty()) {
                log.warn("未找到 SqlSessionFactory，无法注册分片拦截器");
                return;
            }
            
            log.info("找到 {} 个 SqlSessionFactory", sqlSessionFactories.size());
            
            // 尝试获取 FluxShardingInterceptor Bean
            FluxShardingInterceptor fluxShardingInterceptor = getShardingInterceptor();
            
            if (fluxShardingInterceptor == null) {
                log.warn("========== FluxShardingInterceptor Bean 不存在 ==========");
                log.warn("可能的原因：");
                log.warn("1. app.sharding.enabled 配置值不正确（当前值: {}）", enabled);
                log.warn("2. FluxShardingInterceptor 类未被 Spring 扫描到");
                log.warn("3. FluxShardingInterceptor 的 @ConditionalOnProperty 条件不满足");
                log.warn("4. 包扫描路径不包含 com.tylin.data.sharding.interceptor 包");
                return;
            }

            // 注册拦截器到所有 SqlSessionFactory
            int registeredCount = 0;
            for (SqlSessionFactory sqlSessionFactory : sqlSessionFactories) {
                org.apache.ibatis.session.Configuration configuration = sqlSessionFactory.getConfiguration();
                if (!configuration.getInterceptors().contains(fluxShardingInterceptor)) {
                    configuration.addInterceptor(fluxShardingInterceptor);
                    registeredCount++;
                    log.info("分片拦截器已注册到 SqlSessionFactory: {}", sqlSessionFactory.getClass().getName());
                } else {
                    log.debug("分片拦截器已存在于 SqlSessionFactory，跳过重复注册");
                }
            }
            
            if (registeredCount > 0) {
                log.info("成功注册分片拦截器到 {} 个 SqlSessionFactory", registeredCount);
            } else {
                log.warn("分片拦截器未注册到任何 SqlSessionFactory");
            }
        } catch (Exception e) {
            // 如果 FluxShardingInterceptor 不存在（分片功能未启用），记录警告但不抛出异常
            log.warn("注册分片拦截器时发生异常: {}", e.getMessage());
            log.debug("详细错误信息", e);
        }
    }
}


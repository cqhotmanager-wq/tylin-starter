package com.chunyuw.data.datasource;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

/**
 * JDBC 数据源启用条件。
 *
 * <p>当配置了 <code>spring.datasource.url</code> 或 <code>spring.datasource.jdbc-url</code>
 * 时才启用数据源自动配置，避免在无数据库场景下误创建连接池。</p>
 *
 * @author reagan
 */
public class OnJdbcDataSourceCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        String url = context.getEnvironment().getProperty("spring.datasource.url");
        String jdbcUrl = context.getEnvironment().getProperty("spring.datasource.jdbc-url");
        return StringUtils.hasText(url) || StringUtils.hasText(jdbcUrl);
    }
}

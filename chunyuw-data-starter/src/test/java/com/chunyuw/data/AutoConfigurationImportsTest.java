package com.chunyuw.data;

import com.chunyuw.data.autoconfigure.DataSourceAutoConfiguration;
import com.chunyuw.data.autoconfigure.MybatisAutoConfiguration;
import com.chunyuw.data.mybatis.annotation.EnableMybatisScanner;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.zaxxer.hikari.HikariDataSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AutoConfigurationImportsTest {

    @Test
    @DisplayName("自动配置入口可加载且不暴露历史分片能力")
    void importsAreLoadableAndDoNotExposeSharding() throws Exception {
        var resource = getClass().getClassLoader().getResourceAsStream(
                "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports");
        assertNotNull(resource);
        try (var reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            for (var className : reader.lines().filter(line -> !line.isBlank()).toList()) {
                assertFalse(className.contains("sharding"));
                assertFalse(className.contains("DynamicDataSource"));
                Class.forName(className);
            }
        }
    }

    @Test
    @DisplayName("Hikari 数据源和 MyBatis 基础 Bean 可以自动创建")
    void singleDatasourceMyBatisBeansAreCreated() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(DataSourceAutoConfiguration.class, MybatisAutoConfiguration.class))
                .withPropertyValues(
                        "spring.datasource.url=jdbc:mysql://localhost:3306/chunyuw",
                        "spring.datasource.username=root",
                        "spring.datasource.password=change-me",
                        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
                        "spring.datasource.hikari.maximum-pool-size=20",
                        "spring.datasource.hikari.minimum-idle=5",
                        "spring.datasource.hikari.pool-name=ChunyuWHikariPool",
                        "mybatis.base-package=com.chunyuw.data.testmapper",
                        "mybatis.mapper-locations=classpath*:mapper/test/*.xml",
                        "mybatis.type-aliases-package=com.chunyuw.data.testentity",
                        "mybatis.configuration.map-underscore-to-camel-case=true"
                )
                .run(context -> {
                    HikariDataSource dataSource = context.getBean(HikariDataSource.class);
                    assertEquals("jdbc:mysql://localhost:3306/chunyuw", dataSource.getJdbcUrl());
                    assertEquals("ChunyuWHikariPool", dataSource.getPoolName());
                    assertEquals(20, dataSource.getMaximumPoolSize());
                    assertEquals(5, dataSource.getMinimumIdle());
                    assertNotNull(context.getBean(SqlSessionFactory.class));
                    assertNotNull(context.getBean(SqlSessionTemplate.class));
                    assertNotNull(context.getBean(PlatformTransactionManager.class));
                    assertNotNull(context.getBean(com.chunyuw.data.testmapper.TestUserMapper.class));
                });
    }

    @Test
    @DisplayName("@EnableMybatisScanner 的扫描包优先于 yml 配置")
    void annotationScannerOverridesPropertyScanner() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(DataSourceAutoConfiguration.class, MybatisAutoConfiguration.class))
                .withUserConfiguration(AnnotationScannerConfig.class)
                .withPropertyValues(
                        "spring.datasource.url=jdbc:mysql://localhost:3306/chunyuw",
                        "spring.datasource.username=root",
                        "spring.datasource.password=change-me",
                        "mybatis.base-package=com.chunyuw.data.testmapper"
                )
                .run(context -> {
                    assertNotNull(context.getBean(com.chunyuw.data.annotationmapper.AnnotationOnlyMapper.class));
                    assertNull(context.getBeanProvider(com.chunyuw.data.testmapper.TestUserMapper.class).getIfAvailable());
                });
    }

    @EnableMybatisScanner(basePackages = "com.chunyuw.data.annotationmapper")
    static class AnnotationScannerConfig {
    }
}

package com.chunyuw.data.mybatis;

import org.apache.ibatis.session.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MyBatis 基础属性。
 *
 * <p>绑定 <code>mybatis</code> 前缀，提供 Mapper 扫描、XML 位置、别名包和全局配置入口。</p>
 *
 * @author reagan
 */
@ConfigurationProperties(prefix = "mybatis")
public class MybatisProperties {

    private String basePackage;
    private String mapperLocations = "classpath*:mapper/**/*.xml";
    private String typeAliasesPackage;
    private final Configuration configuration = new Configuration();

    public String getBasePackage() {
        return basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public String getMapperLocations() {
        return mapperLocations;
    }

    public void setMapperLocations(String mapperLocations) {
        this.mapperLocations = mapperLocations;
    }

    public String getTypeAliasesPackage() {
        return typeAliasesPackage;
    }

    public void setTypeAliasesPackage(String typeAliasesPackage) {
        this.typeAliasesPackage = typeAliasesPackage;
    }

    public Configuration getConfiguration() {
        return configuration;
    }
}

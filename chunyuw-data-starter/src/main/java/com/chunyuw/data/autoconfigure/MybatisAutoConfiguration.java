package com.chunyuw.data.autoconfigure;

import com.chunyuw.data.mybatis.ConfigurationCustomizer;
import com.chunyuw.data.mybatis.MybatisProperties;
import com.chunyuw.data.mybatis.annotation.EnableMybatisScanner;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;
import java.util.List;

/**
 * MyBatis 自动配置。
 *
 * <p>负责创建 {@link SqlSessionFactory}、{@link SqlSessionTemplate}，并在配置了
 * <code>mybatis.base-package</code> 时注册 Mapper 扫描器。</p>
 *
 * @author reagan
 */
@AutoConfiguration(after = DataSourceAutoConfiguration.class)
@ConditionalOnClass({SqlSessionFactory.class, SqlSessionFactoryBean.class, MapperScannerConfigurer.class})
@ConditionalOnBean(DataSource.class)
@EnableConfigurationProperties(MybatisProperties.class)
public class MybatisAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(MybatisAutoConfiguration.class);

    /**
     * 创建 MyBatis 会话工厂。
     *
     * @param dataSource 数据源
     * @param properties MyBatis 基础配置
     * @param customizers 可插拔配置定制器
     * @return 会话工厂
     * @throws Exception 配置加载或工厂创建失败时抛出
     */
    @Bean
    @ConditionalOnMissingBean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource,
                                               MybatisProperties properties,
                                               List<ConfigurationCustomizer> customizers) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setTypeAliasesPackage(properties.getTypeAliasesPackage());
        factoryBean.setMapperLocations(resolveMapperLocations(properties.getMapperLocations()));
        factoryBean.setConfiguration(applyCustomizers(properties, customizers));
        log.info("MyBatis 会话工厂已初始化: mapperLocations={}, typeAliasesPackage={}",
                properties.getMapperLocations(), properties.getTypeAliasesPackage());
        return factoryBean.getObject();
    }

    /**
     * 创建 MyBatis 模板。
     *
     * @param sqlSessionFactory 会话工厂
     * @return 线程安全模板
     */
    @Bean
    @ConditionalOnMissingBean
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    /**
     * 基于配置属性注册 Mapper 扫描器。
     *
     * <p>如果业务已经通过 {@link EnableMybatisScanner} 显式启用扫描，则该 Bean 会被跳过。</p>
     *
     * @param environment 当前环境
     * @return Mapper 扫描器
     */
    @Bean(name = "mybatisMapperScannerConfigurer")
    @ConditionalOnProperty(prefix = "mybatis", name = "base-package")
    @ConditionalOnMissingBean(name = "mybatisMapperScannerConfigurer")
    public static MapperScannerConfigurer mapperScannerConfigurer(Environment environment) {
        String basePackage = environment.getRequiredProperty("mybatis.base-package");
        MapperScannerConfigurer configurer = new MapperScannerConfigurer();
        configurer.setBasePackage(basePackage);
        configurer.setProcessPropertyPlaceHolders(true);
        configurer.setSqlSessionFactoryBeanName("sqlSessionFactory");
        log.info("已通过 mybatis.base-package 注册 Mapper 扫描包: {}", basePackage);
        return configurer;
    }

    private Resource[] resolveMapperLocations(String mapperLocations) throws Exception {
        return new PathMatchingResourcePatternResolver().getResources(mapperLocations);
    }

    private org.apache.ibatis.session.Configuration applyCustomizers(MybatisProperties properties,
                                                                     List<ConfigurationCustomizer> customizers) {
        org.apache.ibatis.session.Configuration configuration = properties.getConfiguration();
        if (customizers != null) {
            customizers.forEach(customizer -> customizer.customize(configuration));
        }
        return configuration;
    }
}

package com.chunyuw.data.mybatis.scanner;

import com.chunyuw.data.mybatis.annotation.EnableMybatisScanner;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.StringJoiner;

/**
 * `@EnableMybatisScanner` 的注册器。
 *
 * <p>通过编程方式注册 {@link MapperScannerConfigurer}，不依赖 {@code @MapperScan}。</p>
 *
 * @author reagan
 */
public class MybatisScannerRegistrar implements ImportBeanDefinitionRegistrar {

    private static final Logger log = LoggerFactory.getLogger(MybatisScannerRegistrar.class);

    private static final String BEAN_NAME = "mybatisMapperScannerConfigurer";

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        Map<String, Object> attributes = importingClassMetadata.getAnnotationAttributes(EnableMybatisScanner.class.getName());
        if (attributes == null) {
            return;
        }

        String[] basePackages = (String[]) attributes.get("basePackages");
        String resolvedPackages = resolvePackages(importingClassMetadata, basePackages);
        if (!StringUtils.hasText(resolvedPackages) || registry.containsBeanDefinition(BEAN_NAME)) {
            return;
        }

        BeanDefinitionBuilder builder = BeanDefinitionBuilder.rootBeanDefinition(MapperScannerConfigurer.class);
        builder.addPropertyValue("basePackage", resolvedPackages);
        builder.addPropertyValue("processPropertyPlaceHolders", true);
        builder.addPropertyValue("sqlSessionFactoryBeanName", "sqlSessionFactory");

        registry.registerBeanDefinition(BEAN_NAME, builder.getBeanDefinition());
        log.info("已通过 @EnableMybatisScanner 注册 Mapper 扫描包: {}", resolvedPackages);
    }

    private String resolvePackages(AnnotationMetadata metadata, String[] basePackages) {
        if (basePackages != null && basePackages.length > 0) {
            StringJoiner joiner = new StringJoiner(",");
            for (String basePackage : basePackages) {
                if (StringUtils.hasText(basePackage)) {
                    joiner.add(basePackage.trim());
                }
            }
            return joiner.toString();
        }
        String className = metadata.getClassName();
        int index = className.lastIndexOf('.');
        return index > 0 ? className.substring(0, index) : className;
    }
}

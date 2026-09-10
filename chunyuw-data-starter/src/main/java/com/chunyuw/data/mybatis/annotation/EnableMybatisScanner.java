package com.chunyuw.data.mybatis.annotation;

import com.chunyuw.data.mybatis.scanner.MybatisScannerRegistrar;
import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 启用 MyBatis Mapper 扫描。
 *
 * <p>当业务方需要显式指定扫描包时，可通过该注解覆盖 yml 中的
 * <code>mybatis.base-package</code> 配置。</p>
 *
 * @author reagan
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import(MybatisScannerRegistrar.class)
public @interface EnableMybatisScanner {

    /**
     * Mapper 扫描包。
     *
     * @return 包名列表
     */
    String[] basePackages() default {};
}

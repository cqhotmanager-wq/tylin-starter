package com.chunyuw.data.mybatis;

import org.apache.ibatis.session.Configuration;

/**
 * MyBatis 全局配置定制器。
 *
 * <p>业务方可通过实现该接口，对 MyBatis {@link Configuration} 进行二次调整。</p>
 *
 * @author reagan
 */
@FunctionalInterface
public interface ConfigurationCustomizer {

    /**
     * 定制 MyBatis 全局配置。
     *
     * @param configuration MyBatis 配置对象
     */
    void customize(Configuration configuration);
}

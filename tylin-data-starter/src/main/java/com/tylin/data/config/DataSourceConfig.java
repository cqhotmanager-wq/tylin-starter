package com.tylin.data.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.tylin.data.handler.BaseMetaObjectHandler;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数据源配置类
 * 配置MyBatis-Plus相关功能，包括分页插件、数据库类型识别等
 * 支持多种数据库类型，可根据配置自动适配
 * 
 * @author reagan
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.datasource", name = "url")
@MapperScan(basePackages = "${mybatis-plus.mapper-packages}")
public class DataSourceConfig {

    /**
     * MyBatis-Plus分页插件配置
     * 根据配置的数据库类型自动设置对应的分页插件
     * 支持MySQL、Oracle、达梦、PostgreSQL、SQL Server等主流数据库
     * 
     * @param dbType 数据库类型，从配置文件中读取
     * @return MyBatis-Plus拦截器
     */
    /**
     * MyBatis-Plus拦截器配置
     * 配置分页插件和数据权限插件
     * 
     * @param dbType 数据库类型，从配置文件中读取
     * @param dataPermissionHandlerClassName 数据权限处理器，通过@Value注入全限定类名对应的Bean
     *                             在application.yml中配置：mybatis-plus.configuration.data-permission-handler: 实现类的全限定名
     * @return MyBatis-Plus拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor(@Value("${mybatis-plus.configuration.db-type:mysql}") String dbType,
                                                         @Value("${mybatis-plus.configuration.data-permission-handler:}") String dataPermissionHandlerClassName,
                                                         ApplicationContext applicationContext) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 先加载 数据权限拦截，再拼接 分页，不然where条件会和某些分页方言冲突

        // 配置数据权限插件
        DataPermissionHandler dataPermissionHandler = null;
        if (dataPermissionHandlerClassName != null && !dataPermissionHandlerClassName.trim().isEmpty()) {
            try {
                // 尝试从Spring容器中获取已注册的DataPermissionHandler Bean
                dataPermissionHandler = applicationContext.getBean(DataPermissionHandler.class);
            } catch (Exception e) {
                // 如果容器中没有，则尝试通过反射创建实例
                try {
                    Class<?> handlerClass = Class.forName(dataPermissionHandlerClassName);
                    dataPermissionHandler = (DataPermissionHandler) handlerClass.getDeclaredConstructor().newInstance();
                } catch (Exception ex) {
                    // 记录警告信息，但不阻止应用启动
                    System.err.println("警告: 无法创建DataPermissionHandler实例: " + dataPermissionHandlerClassName);
                    ex.printStackTrace();
                }
            }
        }

        // 如果成功获取或创建了DataPermissionHandler实例，则添加数据权限插件
        if (dataPermissionHandler != null) {
            System.out.println("开始配置数据权限插件");
            DataPermissionInterceptor innerInterceptor = new DataPermissionInterceptor();
            innerInterceptor.setDataPermissionHandler(dataPermissionHandler);
            interceptor.addInnerInterceptor(innerInterceptor);
        }


        // 根据配置自动识别数据库类型，设置分页插件
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor();
        // 设置数据库类型，可根据需求切换
        switch (dbType.toLowerCase()) {
            case "mysql":
                pagination.setDbType(DbType.MYSQL);
                break;
            case "oracle":
                pagination.setDbType(DbType.ORACLE);
                break;
            case "dm":    // 达梦数据库
            case "dameng":
                pagination.setDbType(DbType.DM);
                break;
            case "postgresql":
            case "pg":
                pagination.setDbType(DbType.POSTGRE_SQL);
                break;
            case "sqlserver":
            case "sql_server":
            case "mssql":
                pagination.setDbType(DbType.SQL_SERVER);
                break;
            // 还可以继续扩展其他数据库
            default:
                pagination.setDbType(DbType.MYSQL); // 默认mysql
        }
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }



    @Bean
    public BaseMetaObjectHandler baseMetaObjectHandler() {
        return new BaseMetaObjectHandler();
    }
}

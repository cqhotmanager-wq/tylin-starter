package com.tylin.workflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Flowable 配置属性
 */
@ConfigurationProperties(prefix = "flowable")
public class FlowableProperties {

    /**
     * 是否启用 Flowable 模块
     */
    private boolean enabled = true;

    /**
     * 数据库配置
     */
    private Database database = new Database();

    /**
     * 数据库配置类
     */
    public static class Database {
        /**
         * 数据库 URL
         */
        private String url = "jdbc:mysql://localhost:3306/flowable?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";

        /**
         * 数据库用户名
         */
        private String username = "root";

        /**
         * 数据库密码
         */
        private String password = "123456";

        /**
         * 数据库驱动类名
         */
        private String driverClassName = "com.mysql.cj.jdbc.Driver";

        /**
         * 数据库 schema 更新策略
         * true: 自动创建表
         * false: 不创建表
         * drop-create: 删除并重新创建表
         */
        private String databaseSchemaUpdate = "true";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }

        public String getDatabaseSchemaUpdate() {
            return databaseSchemaUpdate;
        }

        public void setDatabaseSchemaUpdate(String databaseSchemaUpdate) {
            this.databaseSchemaUpdate = databaseSchemaUpdate;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Database getDatabase() {
        return database;
    }

    public void setDatabase(Database database) {
        this.database = database;
    }
}

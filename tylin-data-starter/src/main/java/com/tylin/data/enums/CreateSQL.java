package com.tylin.data.enums;

public enum CreateSQL {
    DM("dm", "CREATE TABLE IF NOT EXISTS sharding_metadata (\n" +
            "    id BIGINT IDENTITY(1,1) PRIMARY KEY,\n" +
            "    logic_table VARCHAR(100) NOT NULL,\n" +
            "    physical_table VARCHAR(100) NOT NULL,\n" +
            "    sharding_key VARCHAR(100) NOT NULL,\n" +
            "    table_index INT NOT NULL,\n" +
            "    start_time DATETIME,\n" +
            "    end_time DATETIME,\n" +
            "    db_name VARCHAR(100),\n" +
            "    create_time DATETIME NOT NULL,\n" +
            "    update_time DATETIME NOT NULL,\n" +
            "    CONSTRAINT uk_logic_sharding UNIQUE (logic_table, sharding_key)\n" +
            ");\n" +
            "\n" +
            "COMMENT ON TABLE sharding_metadata IS '分片元数据表';\n" +
            "COMMENT ON COLUMN sharding_metadata.id IS '主键ID';\n" +
            "COMMENT ON COLUMN sharding_metadata.logic_table IS '逻辑表名';\n" +
            "COMMENT ON COLUMN sharding_metadata.physical_table IS '物理表名';\n" +
            "COMMENT ON COLUMN sharding_metadata.sharding_key IS '分片键值';\n" +
            "COMMENT ON COLUMN sharding_metadata.table_index IS '分表索引';\n" +
            "COMMENT ON COLUMN sharding_metadata.start_time IS '开始时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.end_time IS '结束时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.db_name IS '数据库名称';\n" +
            "COMMENT ON COLUMN sharding_metadata.create_time IS '创建时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.update_time IS '更新时间';\n" +
            "\n" +
            "CREATE INDEX idx_logic_table ON sharding_metadata(logic_table);\n" +
            "CREATE INDEX idx_table_index ON sharding_metadata(logic_table, table_index);\n" +
            "CREATE INDEX idx_db_name ON sharding_metadata(db_name);"),

    MYSQL("mysql", "CREATE TABLE IF NOT EXISTS sharding_metadata (\n" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY,\n" +
            "logic_table VARCHAR(100) NOT NULL COMMENT '逻辑表名',\n" +
            "physical_table VARCHAR(100) NOT NULL COMMENT '物理表名',\n" +
            "sharding_key VARCHAR(100) NOT NULL COMMENT '分片键值',\n" +
            "table_index INT NOT NULL COMMENT '分表索引',\n" +
            "start_time DATETIME COMMENT '开始时间',\n" +
            "end_time DATETIME COMMENT '结束时间',\n" +
            "db_name VARCHAR(100) COMMENT '数据库名称',\n" +
            "create_time DATETIME NOT NULL COMMENT '创建时间',\n" +
            "update_time DATETIME NOT NULL COMMENT '更新时间',\n" +
            "UNIQUE KEY uk_logic_sharding (logic_table, sharding_key),\n" +
            "KEY idx_logic_table (logic_table),\n" +
            "KEY idx_table_index (logic_table, table_index),\n" +
            "KEY idx_db_name (db_name)\n" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分片元数据表'"),

    POSTGRESQL("postgresql", "CREATE TABLE IF NOT EXISTS sharding_metadata (\n" +
            "    id BIGSERIAL PRIMARY KEY,\n" +
            "    logic_table VARCHAR(100) NOT NULL,\n" +
            "    physical_table VARCHAR(100) NOT NULL,\n" +
            "    sharding_key VARCHAR(100) NOT NULL,\n" +
            "    table_index INT NOT NULL,\n" +
            "    start_time TIMESTAMP,\n" +
            "    end_time TIMESTAMP,\n" +
            "    db_name VARCHAR(100),\n" +
            "    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\n" +
            "    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,\n" +
            "    CONSTRAINT uk_logic_sharding UNIQUE (logic_table, sharding_key)\n" +
            ");\n" +
            "\n" +
            "COMMENT ON TABLE sharding_metadata IS '分片元数据表';\n" +
            "COMMENT ON COLUMN sharding_metadata.id IS '主键ID';\n" +
            "COMMENT ON COLUMN sharding_metadata.logic_table IS '逻辑表名';\n" +
            "COMMENT ON COLUMN sharding_metadata.physical_table IS '物理表名';\n" +
            "COMMENT ON COLUMN sharding_metadata.sharding_key IS '分片键值';\n" +
            "COMMENT ON COLUMN sharding_metadata.table_index IS '分表索引';\n" +
            "COMMENT ON COLUMN sharding_metadata.start_time IS '开始时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.end_time IS '结束时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.db_name IS '数据库名称';\n" +
            "COMMENT ON COLUMN sharding_metadata.create_time IS '创建时间';\n" +
            "COMMENT ON COLUMN sharding_metadata.update_time IS '更新时间';\n" +
            "\n" +
            "CREATE INDEX idx_logic_table ON sharding_metadata(logic_table);\n" +
            "CREATE INDEX idx_table_index ON sharding_metadata(logic_table, table_index);\n" +
            "CREATE INDEX idx_db_name ON sharding_metadata(db_name);"),

    SQLSERVER("sqlserver", "IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'sharding_metadata')\n" +
            "BEGIN\n" +
            "    CREATE TABLE sharding_metadata (\n" +
            "        id BIGINT IDENTITY(1,1) PRIMARY KEY,\n" +
            "        logic_table VARCHAR(100) NOT NULL,\n" +
            "        physical_table VARCHAR(100) NOT NULL,\n" +
            "        sharding_key VARCHAR(100) NOT NULL,\n" +
            "        table_index INT NOT NULL,\n" +
            "        start_time DATETIME2,\n" +
            "        end_time DATETIME2,\n" +
            "        db_name VARCHAR(100),\n" +
            "        create_time DATETIME2 NOT NULL DEFAULT GETDATE(),\n" +
            "        update_time DATETIME2 NOT NULL DEFAULT GETDATE(),\n" +
            "        CONSTRAINT uk_logic_sharding UNIQUE (logic_table, sharding_key)\n" +
            "    );\n" +
            "\n" +
            "    -- 添加注释\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', \n" +
            "        @value = N'分片元数据表',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'主键ID',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'id';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'逻辑表名',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'logic_table';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'物理表名',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'physical_table';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'分片键值',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'sharding_key';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'分表索引',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'table_index';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'开始时间',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'start_time';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'结束时间',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'end_time';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'数据库名称',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'db_name';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'创建时间',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'create_time';\n" +
            "\n" +
            "    EXEC sys.sp_addextendedproperty \n" +
            "        @name = N'MS_Description', @value = N'更新时间',\n" +
            "        @level0type = N'SCHEMA', @level0name = 'dbo',\n" +
            "        @level1type = N'TABLE', @level1name = 'sharding_metadata',\n" +
            "        @level2type = N'COLUMN', @level2name = 'update_time';\n" +
            "    \n" +
            "    -- 创建索引\n" +
            "    CREATE INDEX idx_logic_table ON sharding_metadata(logic_table);\n" +
            "    CREATE INDEX idx_table_index ON sharding_metadata(logic_table, table_index);\n" +
            "    CREATE INDEX idx_db_name ON sharding_metadata(db_name);\n" +
            "END");

    private final String dbType;
    private final String sql;

    CreateSQL(String dbType, String sql) {
        this.dbType = dbType;
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }

    public String getDbType() {
        return dbType;
    }

    /**
     * 根据数据库类型字符串获取对应的枚举值
     * @param dbType 数据库类型字符串，如 "dm", "mysql", "postgresql", "sqlserver"
     * @return 对应的枚举值，未找到时返回null
     */
    public static CreateSQL fromDbType(String dbType) {
        if (dbType == null || dbType.trim().isEmpty()) {
            return null;
        }

        String normalizedType = dbType.trim().toLowerCase();
        for (CreateSQL createSQL : CreateSQL.values()) {
            if (createSQL.dbType.equals(normalizedType)) {
                return createSQL;
            }
        }
        return null;
    }

    /**
     * 根据数据库类型字符串获取对应的SQL语句
     * @param dbType 数据库类型字符串
     * @return 对应的SQL语句，未找到时返回null
     */
    public static String getSqlByDbType(String dbType) {
        CreateSQL createSQL = fromDbType(dbType);
        return createSQL != null ? createSQL.getSql() : null;
    }
}
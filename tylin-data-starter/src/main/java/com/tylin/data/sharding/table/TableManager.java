package com.tylin.data.sharding.table;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 表管理器
 * 负责自动建表
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
public class TableManager {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 基于模板表创建新表
     *
     * @param templateTable 模板表名
     * @param newTable 新表名
     * @return 是否创建成功
     */
    public boolean createTableLike(String templateTable, String newTable) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法创建表");
            return false;
        }

        try {
            // 检查表是否已存在（通过元数据表查询，兼容所有数据库）
            if (tableExists(newTable)) {
                log.debug("表已存在: {}", newTable);
                return true;
            }

            // 基于模板表创建新表
            String sql = String.format("CREATE TABLE %s LIKE %s", newTable, templateTable);
            jdbcTemplate.execute(sql);
            log.info("创建表成功: {} (基于模板表: {})", newTable, templateTable);
            return true;
        } catch (Exception e) {
            log.error("创建表失败: templateTable={}, newTable={}", templateTable, newTable, e);
            return false;
        }
    }

    /**
     * 检查表是否存在
     * 通过查询 sharding_metadata 表来判断，保持对各种数据库的兼容性
     * 不依赖数据库特定的系统表（如 MySQL 的 information_schema）
     *
     * @param tableName 表名（物理表名）
     * @return 是否存在
     */
    public boolean tableExists(String tableName) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法检查表是否存在");
            return false;
        }

        try {
            // 直接查询 sharding_metadata 表，通过 physical_table 字段判断
            // 这种方式兼容所有数据库，因为查询的是我们自己的元数据表
            String sql = "SELECT COUNT(*) FROM sharding_metadata WHERE physical_table = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count > 0;
        } catch (Exception e) {
            log.warn("检查表是否存在失败: {}", tableName, e);
            return false;
        }
    }

    /**
     * 检查表是否存在（通过逻辑表名和物理表名）
     * 通过查询 sharding_metadata 表来判断，保持对各种数据库的兼容性
     *
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 是否存在
     */
    public boolean tableExists(String logicTable, String physicalTable) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法检查表是否存在");
            return false;
        }

        try {
            // 直接查询 sharding_metadata 表，通过 logic_table 和 physical_table 字段判断
            // 这种方式兼容所有数据库，因为查询的是我们自己的元数据表
            String sql = "SELECT COUNT(*) FROM sharding_metadata WHERE logic_table = ? AND physical_table = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, logicTable, physicalTable);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查表是否存在失败: logicTable={}, physicalTable={}", logicTable, physicalTable, e);
            return false;
        }
    }

    /**
     * 批量创建表
     *
     * @param templateTable 模板表名
     * @param newTables 新表名列表
     * @return 成功创建的表数量
     */
    public int createTablesLike(String templateTable, List<String> newTables) {
        int successCount = 0;
        for (String newTable : newTables) {
            if (createTableLike(templateTable, newTable)) {
                successCount++;
            }
        }
        return successCount;
    }
}


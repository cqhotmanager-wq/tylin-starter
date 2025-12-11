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
            // 检查表是否已存在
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
     *
     * @param tableName 表名
     * @return 是否存在
     */
    public boolean tableExists(String tableName) {
        if (jdbcTemplate == null) {
            return false;
        }

        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查表是否存在失败: {}", tableName, e);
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


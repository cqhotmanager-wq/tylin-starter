package com.tylin.data.sharding.interceptor;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * Flux SQL 重写辅助类
 * 用于重写 SQL 中的表名
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class FluxSqlRewriteHelper {

    /**
     * 重写 SQL 中的表名
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteTableName(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        // 使用正则表达式替换表名
        // 匹配表名（考虑引号、反引号、方括号等）
        String pattern = "(?i)\\b" + Pattern.quote(logicTable) + "\\b";
        String rewritten = sql.replaceAll(pattern, physicalTable);

        if (!sql.equals(rewritten)) {
            log.debug("SQL 重写: {} -> {}", sql, rewritten);
        }

        return rewritten;
    }

    /**
     * 重写 INSERT SQL
     */
    public static String rewriteInsert(String sql, String logicTable, String physicalTable) {
        return rewriteTableName(sql, logicTable, physicalTable);
    }

    /**
     * 重写 UPDATE SQL
     */
    public static String rewriteUpdate(String sql, String logicTable, String physicalTable) {
        return rewriteTableName(sql, logicTable, physicalTable);
    }

    /**
     * 重写 DELETE SQL
     */
    public static String rewriteDelete(String sql, String logicTable, String physicalTable) {
        return rewriteTableName(sql, logicTable, physicalTable);
    }

    /**
     * 重写 SELECT SQL（单表）
     */
    public static String rewriteSelect(String sql, String logicTable, String physicalTable) {
        return rewriteTableName(sql, logicTable, physicalTable);
    }

    /**
     * 重写多表 JOIN SQL
     *
     * @param sql 原始 SQL
     * @param tableMappings 表名映射（逻辑表名 -> 物理表名）
     * @return 重写后的 SQL
     */
    public static String rewriteJoin(String sql, java.util.Map<String, String> tableMappings) {
        if (sql == null || tableMappings == null || tableMappings.isEmpty()) {
            return sql;
        }

        String rewritten = sql;
        for (java.util.Map.Entry<String, String> entry : tableMappings.entrySet()) {
            rewritten = rewriteTableName(rewritten, entry.getKey(), entry.getValue());
        }

        return rewritten;
    }
}


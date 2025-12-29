package com.tylin.data.sharding.interceptor;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * Data SQL 重写辅助类
 * 用于重写 SQL 中的表名
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
public class DataSqlRewriteHelper {

    /**
     * 重写 SQL 中的表名（通用方法）
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteTableName(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            log.warn("SQL重写参数为空: sql={}, logicTable={}, physicalTable={}", sql, logicTable, physicalTable);
            return sql;
        }

        // 使用正则表达式替换表名
        // 匹配表名（考虑引号、反引号、方括号等）
        // 支持多种格式：`table_name`, [table_name], "table_name", table_name
        String pattern = "(?i)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)";
        String rewritten = sql.replaceAll(pattern, "$1" + physicalTable + "$2");

        if (!sql.equals(rewritten)) {
            log.debug("SQL 重写成功: 逻辑表 {} -> 物理表 {}, 原始: {}, 重写后: {}", 
                    logicTable, physicalTable, sql, rewritten);
        } else {
            log.warn("SQL 重写失败: 逻辑表 {} 未在SQL中找到, SQL: {}", logicTable, sql);
        }

        return rewritten;
    }

    /**
     * 重写 INSERT SQL
     * INSERT INTO table_name (col1, col2) VALUES (...)
     * INSERT INTO table_name SET col1=val1, col2=val2
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteInsert(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        // INSERT INTO 语句中的表名通常在 INTO 关键字之后
        // 匹配: INSERT INTO table_name 或 INSERT INTO `table_name` 或 INSERT INTO [table_name]
        String pattern = "(?i)(INSERT\\s+INTO\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)";
        String rewritten = sql.replaceAll(pattern, "$1$2" + physicalTable + "$3");

        if (!sql.equals(rewritten)) {
            log.debug("INSERT SQL 重写成功: 逻辑表 {} -> 物理表 {}", logicTable, physicalTable);
        } else {
            // 如果上面的模式没匹配到，使用通用方法
            rewritten = rewriteTableName(sql, logicTable, physicalTable);
        }

        return rewritten;
    }

    /**
     * 重写 UPDATE SQL
     * UPDATE table_name SET col1=val1 WHERE ...
     * UPDATE table_name AS alias SET ... WHERE ...
     * UPDATE table1, table2 SET ... WHERE ... (多表更新，只处理第一个表)
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteUpdate(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        // UPDATE 语句中的表名在 UPDATE 关键字之后
        // 匹配: UPDATE table_name SET 或 UPDATE `table_name` SET 或 UPDATE table_name AS alias SET
        // 考虑可能的别名: UPDATE table_name AS t SET 或 UPDATE table_name t SET
        String pattern = "(?i)(UPDATE\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)(\\s+(?:AS\\s+)?[a-zA-Z_][a-zA-Z0-9_]*)?(\\s+SET)";
        String rewritten = sql.replaceAll(pattern, "$1$2" + physicalTable + "$3$4$5");

        if (!sql.equals(rewritten)) {
            log.debug("UPDATE SQL 重写成功: 逻辑表 {} -> 物理表 {}", logicTable, physicalTable);
        } else {
            // 如果上面的模式没匹配到，尝试匹配不带 SET 的情况（可能在其他位置）
            // 或者使用通用方法
            rewritten = rewriteTableName(sql, logicTable, physicalTable);
        }

        return rewritten;
    }

    /**
     * 重写 DELETE SQL
     * DELETE FROM table_name WHERE ...
     * DELETE table_name FROM table_name WHERE ...
     * DELETE alias FROM table_name AS alias WHERE ...
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteDelete(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            log.warn("DELETE SQL 重写参数为空: sql={}, logicTable={}, physicalTable={}", sql, logicTable, physicalTable);
            return sql;
        }

        String originalSql = sql;
        
        // DELETE FROM 语句中的表名在 FROM 关键字之后
        // 匹配: DELETE FROM table_name WHERE 或 DELETE FROM `table_name` WHERE
        // 注意：只匹配 FROM 关键字之后的表名，避免替换 WHERE 条件中的表名
        String pattern1 = "(?i)(DELETE\\s+FROM\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)(\\s+(?:AS\\s+)?[a-zA-Z_][a-zA-Z0-9_]*)?(\\s+(?:WHERE|$))";
        String rewritten = sql.replaceAll(pattern1, "$1$2" + physicalTable + "$3$4$5");

        // DELETE table_name FROM table_name WHERE ... 格式（MySQL 支持）
        if (originalSql.equals(rewritten)) {
            String pattern2 = "(?i)(DELETE\\s+[a-zA-Z_][a-zA-Z0-9_]*\\s+FROM\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)(\\s+(?:AS\\s+)?[a-zA-Z_][a-zA-Z0-9_]*)?(\\s+(?:WHERE|$))";
            rewritten = sql.replaceAll(pattern2, "$1$2" + physicalTable + "$3$4$5");
        }

        if (!originalSql.equals(rewritten)) {
            log.info("DELETE SQL 重写成功: 逻辑表 {} -> 物理表 {}, 原始SQL: {}, 重写后SQL: {}", 
                    logicTable, physicalTable, originalSql, rewritten);
        } else {
            // 如果上面的模式没匹配到，尝试使用通用方法（但要注意可能替换 WHERE 条件中的表名）
            log.warn("DELETE SQL 模式匹配失败，尝试使用通用方法重写: 原始SQL={}, logicTable={}", originalSql, logicTable);
            rewritten = rewriteTableName(sql, logicTable, physicalTable);
            if (!originalSql.equals(rewritten)) {
                log.info("DELETE SQL 使用通用方法重写成功: 逻辑表 {} -> 物理表 {}", logicTable, physicalTable);
            } else {
                log.error("DELETE SQL 重写失败: 逻辑表 {} 未在SQL中找到, SQL: {}", logicTable, originalSql);
            }
        }

        return rewritten;
    }

    /**
     * 重写 SELECT SQL（单表和多表）
     * SELECT ... FROM table_name WHERE ...
     * SELECT ... FROM table_name AS alias WHERE ...
     * SELECT ... FROM table1 JOIN table2 ON ...
     * SELECT ... FROM table1, table2 WHERE ...
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteSelect(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        // SELECT 语句中的表名在 FROM 关键字之后
        // 匹配: SELECT ... FROM table_name WHERE 或 SELECT ... FROM `table_name` WHERE
        // 考虑可能的别名: FROM table_name AS alias 或 FROM table_name alias
        String pattern = "(?i)(FROM\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)(\\s+(?:AS\\s+)?[a-zA-Z_][a-zA-Z0-9_]*)?";
        String rewritten = sql.replaceAll(pattern, "$1$2" + physicalTable + "$3$4");

        // 处理 JOIN 子句中的表名
        // 匹配: JOIN table_name ON 或 JOIN `table_name` ON 或 LEFT JOIN table_name ON
        if (sql.equals(rewritten) || sql.contains("JOIN")) {
            String joinPattern = "(?i)((?:LEFT|RIGHT|INNER|FULL)?\\s*JOIN\\s+)([`\"\\[]?)" + Pattern.quote(logicTable) + "([`\"\\]]?)(\\s+(?:AS\\s+)?[a-zA-Z_][a-zA-Z0-9_]*)?(\\s+ON)";
            rewritten = rewritten.replaceAll(joinPattern, "$1$2" + physicalTable + "$3$4$5");
        }

        if (!sql.equals(rewritten)) {
            log.debug("SELECT SQL 重写成功: 逻辑表 {} -> 物理表 {}", logicTable, physicalTable);
        } else {
            // 如果上面的模式没匹配到，使用通用方法
            rewritten = rewriteTableName(sql, logicTable, physicalTable);
        }

        return rewritten;
    }

    /**
     * 重写分页查询 SQL
     * 分页查询通常包含 LIMIT 和 OFFSET 子句
     * SELECT ... FROM table_name WHERE ... LIMIT ? OFFSET ?
     * SELECT ... FROM table_name WHERE ... LIMIT ?, ?
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTable 物理表名
     * @return 重写后的 SQL
     */
    public static String rewriteSelectWithPagination(String sql, String logicTable, String physicalTable) {
        if (sql == null || logicTable == null || physicalTable == null) {
            return sql;
        }

        // 分页查询本质上就是 SELECT 查询，先使用 SELECT 重写方法
        String rewritten = rewriteSelect(sql, logicTable, physicalTable);

        // 检查是否包含分页关键字
        boolean hasPagination = rewritten.matches("(?i).*\\bLIMIT\\b.*");
        if (hasPagination) {
            log.debug("检测到分页查询，已重写表名: 逻辑表 {} -> 物理表 {}", logicTable, physicalTable);
        }

        return rewritten;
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
            rewritten = rewriteSelect(rewritten, entry.getKey(), entry.getValue());
        }

        return rewritten;
    }

    /**
     * 使用 UNION ALL 方式重写查询 SQL（查询所有分表）
     * 将单个 SELECT 查询改写成多个 SELECT 的 UNION ALL
     * 
     * 例如：
     * SELECT * FROM user WHERE status = 1
     * 改写成：
     * SELECT * FROM user_0 WHERE status = 1
     * UNION ALL
     * SELECT * FROM user_1 WHERE status = 1
     * UNION ALL
     * SELECT * FROM user_2 WHERE status = 1
     * UNION ALL
     * SELECT * FROM user_3 WHERE status = 1
     *
     * @param sql 原始 SQL
     * @param logicTable 逻辑表名
     * @param physicalTables 所有物理表名列表
     * @return 重写后的 SQL（使用 UNION ALL）
     */
    public static String rewriteSelectWithUnionAll(String sql, String logicTable, java.util.List<String> physicalTables) {
        if (sql == null || logicTable == null || physicalTables == null || physicalTables.isEmpty()) {
            return sql;
        }

        if (physicalTables.size() == 1) {
            // 如果只有一个物理表，直接重写表名
            return rewriteSelect(sql, logicTable, physicalTables.get(0));
        }

        log.info("使用 UNION ALL 方式重写查询: logicTable={}, physicalTables={}", logicTable, physicalTables);

        // 为每个物理表生成 SELECT 语句
        StringBuilder unionSql = new StringBuilder();
        for (int i = 0; i < physicalTables.size(); i++) {
            String physicalTable = physicalTables.get(i);
            String tableRewrittenSql = rewriteSelect(sql, logicTable, physicalTable);
            
            if (i > 0) {
                unionSql.append(" UNION ALL ");
            }
            unionSql.append(tableRewrittenSql);
        }

        String result = unionSql.toString();
        log.debug("UNION ALL 查询重写完成: 原始SQL长度={}, 重写后SQL长度={}", sql.length(), result.length());
        
        return result;
    }
}


package com.tylin.data.sharding.config;

import com.tylin.data.sharding.annotation.ShardingTable;
import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.mapper.ShardingMetadataMapper;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import com.tylin.data.sharding.metadata.service.impl.ShardingMetadataServiceImpl;
import com.tylin.data.sharding.table.TableManager;
import com.tylin.data.sharding.interceptor.FluxShardingInterceptor;
import com.tylin.data.sharding.router.FluxTableRouter;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 分表自动配置类
 * <p>
 * 注意：各个组件（FluxShardingInterceptor、FluxTableRouter、FluxQueryService、TableManager）
 * 已经通过 @Component、@Service 注解自动注册，不需要在这里通过 @Bean 方法重复创建
 * 这样可以避免循环依赖问题
 *
 * @author tylin
 * @since 1.0.0
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "app.sharding", name = "enabled", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties(ShardingProperties.class)
public class ShardingAutoConfiguration implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired(required = false)
    private ShardingProperties shardingProperties;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private TableManager tableManager;

    @Autowired(required = false)
    private ShardingMetadataService shardingMetadataService;

    /**
     * PostConstruct：确认配置类被 Spring 管理
     */
    @PostConstruct
    public void init() {
        log.info("========== ShardingAutoConfiguration PostConstruct 执行 ==========");
        log.info("ShardingProperties: {}", shardingProperties != null ? 
                String.format("enabled=%s, autoCreateTables=%s", 
                        shardingProperties.isEnabled(), shardingProperties.isAutoCreateTables()) : "null");
        log.info("JdbcTemplate: {}", jdbcTemplate != null ? "已注入" : "未注入");
        log.info("TableManager: {}", tableManager != null ? "已注入" : "未注入");
    }

    /**
     * 初始化元数据表
     * 使用 ApplicationListener 延迟初始化，确保 JdbcTemplate 已创建
     */
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        log.info("========== 收到 ContextRefreshedEvent 事件，开始初始化分片功能 ==========");
        
        ApplicationContext context = event.getApplicationContext();
        
        // 检查配置
        if (shardingProperties == null) {
            log.warn("ShardingProperties 未配置，跳过分片功能初始化");
            // 尝试从环境变量读取配置
            String enabled = context.getEnvironment().getProperty("app.sharding.enabled", "false");
            log.info("当前 app.sharding.enabled 配置值: {}", enabled);
            return;
        }
        
        log.info("分片功能已启用，ShardingProperties: enabled={}, autoCreateTables={}", 
                shardingProperties.isEnabled(), shardingProperties.isAutoCreateTables());
        
        // 检查 JdbcTemplate
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未注入，无法初始化元数据表");
            return;
        }
        
        log.info("JdbcTemplate 已注入，开始初始化元数据表");
        
        // 初始化元数据表
        initMetadataTable(jdbcTemplate);
        
        // 自动创建分表（如果启用）
        if (shardingProperties.isAutoCreateTables()) {
            log.info("自动创建分表功能已启用，开始创建分表");
            autoCreateShardingTables(context);
        } else {
            log.debug("自动创建分表功能未启用（app.sharding.auto-create-tables=false）");
        }
    }

    
    /**
     * 初始化元数据表
     */
    private void initMetadataTable(JdbcTemplate jdbcTemplate) {
        log.info("创建分表元数据表");
        try {
            String createTableSql = "CREATE TABLE IF NOT EXISTS sharding_metadata (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "logic_table VARCHAR(100) NOT NULL COMMENT '逻辑表名'," +
                    "physical_table VARCHAR(100) NOT NULL COMMENT '物理表名'," +
                    "sharding_key VARCHAR(100) NOT NULL COMMENT '分片键值'," +
                    "table_index INT NOT NULL COMMENT '分表索引'," +
                    "start_time DATETIME COMMENT '开始时间'," +
                    "end_time DATETIME COMMENT '结束时间'," +
                    "db_name VARCHAR(100) COMMENT '数据库名称'," +
                    "create_time DATETIME NOT NULL COMMENT '创建时间'," +
                    "update_time DATETIME NOT NULL COMMENT '更新时间'," +
                    "UNIQUE KEY uk_logic_sharding (logic_table, sharding_key)," +
                    "KEY idx_logic_table (logic_table)," +
                    "KEY idx_table_index (logic_table, table_index)," +
                    "KEY idx_db_name (db_name)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分片元数据表'";

            jdbcTemplate.execute(createTableSql);
            log.info("分片元数据表初始化完成");
        } catch (Exception e) {
            log.warn("初始化分片元数据表失败", e);
        }
    }
    

    /**
     * 自动创建分表
     */
    private void autoCreateShardingTables(ApplicationContext context) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法自动创建分表");
            return;
        }

        // TableManager 已通过 @Autowired 注入
        if (tableManager == null) {
            log.debug("TableManager 未注入，将直接使用 JdbcTemplate 创建分表");
        }

        try {
            // 收集所有带有 @ShardingTable 注解的类
            Set<Class<?>> shardingTableClasses = new HashSet<>();

            // 1. 扫描 Spring 容器中的 Bean
            String[] beanNames = context.getBeanNamesForAnnotation(ShardingTable.class);
            for (String beanName : beanNames) {
                Class<?> beanClass = context.getType(beanName);
                if (beanClass != null) {
                    shardingTableClasses.add(beanClass);
                }
            }
            log.debug("从 Spring 容器中找到 {} 个带有 @ShardingTable 注解的 Bean", beanNames.length);

            // 2. 扫描类路径（如果配置了扫描包路径）
            if (shardingProperties != null && StringUtils.hasText(shardingProperties.getScanPackages())) {
                String[] packages = shardingProperties.getScanPackages().split(",");
                for (String packageName : packages) {
                    packageName = packageName.trim();
                    if (StringUtils.hasText(packageName)) {
                        Set<Class<?>> scannedClasses = scanClassesFromPackage(packageName);
                        shardingTableClasses.addAll(scannedClasses);
                        log.debug("从包 {} 中扫描到 {} 个带有 @ShardingTable 注解的类", packageName, scannedClasses.size());
                    }
                }
            }

            if (shardingTableClasses.isEmpty()) {
                log.info("未找到带有 @ShardingTable 注解的类");
                return;
            }

            log.info("开始自动创建分表，找到 {} 个分表实体类", shardingTableClasses.size());

            for (Class<?> beanClass : shardingTableClasses) {
                try {
                    ShardingTable shardingTable = beanClass.getAnnotation(ShardingTable.class);
                    if (shardingTable == null) {
                        continue;
                    }

                    String logicTable = shardingTable.value();
                    String templateTable = shardingTable.templateTable();
                    int tableCount = shardingTable.tableCount();

                    // 如果配置了模板表，自动创建所有分表
                    if (templateTable != null && !templateTable.isEmpty()) {
                        String actualTemplateTable = templateTable;
                        
                        // 如果配置的是 SQL 文件名，从 resources 读取并执行
                        if (templateTable.endsWith(".sql")) {
                            actualTemplateTable = createTemplateTableFromSql(templateTable, logicTable);
                            if (actualTemplateTable == null) {
                                log.error("逻辑表 {} 无法从 SQL 文件创建模板表: {}", logicTable, templateTable);
                                continue;
                            }
                        }
                        
                        // 创建分表
                        List<String> physicalTables = new ArrayList<>();
                        for (int i = 0; i < tableCount; i++) {
                            physicalTables.add(logicTable + "_" + i);
                        }

                        // 使用 TableManager 或直接使用 JdbcTemplate
                        int successCount = 0;
                        if (tableManager != null) {
                            successCount = tableManager.createTablesLike(actualTemplateTable, physicalTables);
                        } else {
                            // 如果没有 TableManager，直接使用 JdbcTemplate 创建
                            for (String physicalTable : physicalTables) {
                                if (createTableLike(actualTemplateTable, physicalTable)) {
                                    successCount++;
                                }
                            }
                        }
                        log.info("逻辑表 {} 自动创建分表完成，成功创建 {} 个分表", logicTable, successCount);
                        
                        // 为每个物理表创建基础元数据记录（用于标识物理表存在）
                        // 注意：这里创建的是物理表的基础记录，使用特殊标记分片键
                        // 实际路由时会根据真实分片键动态创建元数据

                        // 动态获取 ShardingMetadataService
                        if (shardingMetadataService != null && successCount > 0) {
                            log.info("写入元数据库中记录分表情况");
                            int metadataCount = 0;
                            for (int i = 0; i < tableCount; i++) {
                                String physicalTable = logicTable + "_" + i;
                                try {
                                    // 使用特殊标记分片键创建物理表的基础元数据记录
                                    // 这样 findAllPhysicalTables 可以找到这些物理表
                                    // 实际路由时会根据真实分片键重新创建或查找元数据
                                    String placeholderShardingKey = "_physical_table_" + i;
                                    
                                    // 检查是否已存在（通过分片键查询）
                                    ShardingMetadata existing = shardingMetadataService.findByLogicTableAndShardingKey(logicTable, placeholderShardingKey);
                                    if (existing == null) {
                                        // 使用 getOrCreatePhysicalTableName 创建元数据记录
                                        String createdTable = shardingMetadataService.getOrCreatePhysicalTableName(
                                                logicTable, placeholderShardingKey, tableCount, shardingTable.strategy());
                                        if (createdTable != null && createdTable.equals(physicalTable)) {
                                            metadataCount++;
                                            log.info("创建物理表基础元数据: logicTable={}, physicalTable={}, tableIndex={}",
                                                    logicTable, physicalTable, i);
                                        }
                                    } else {
                                        metadataCount++;
                                        log.info("物理表基础元数据已存在: logicTable={}, physicalTable={}", logicTable, physicalTable);
                                    }
                                } catch (Exception e) {
                                    log.warn("创建元数据记录失败: logicTable={}, tableIndex={}", logicTable, i, e);
                                }
                            }
                            log.info("逻辑表 {} 创建了 {} 条基础元数据记录（用于标识物理表）", logicTable, metadataCount);
                        }
                    } else {
                        log.debug("逻辑表 {} 未配置模板表，跳过自动创建", logicTable);
                    }
                } catch (Exception e) {
                    log.error("自动创建分表失败，class: {}", beanClass.getName(), e);
                }
            }
        } catch (Exception e) {
            log.error("自动创建分表过程中发生错误", e);
        }
    }


    /**
     * 从指定包路径扫描带有 @ShardingTable 注解的类
     *
     * @param packageName 包路径，例如：com.tylin.springai.entity
     * @return 扫描到的类集合
     */
    private Set<Class<?>> scanClassesFromPackage(String packageName) {
        Set<Class<?>> classes = new HashSet<>();
        try {
            ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();
            String packageSearchPath = "classpath*:" + packageName.replace('.', '/') + "/**/*.class";
            Resource[] resources = resourcePatternResolver.getResources(packageSearchPath);

            MetadataReaderFactory metadataReaderFactory = new CachingMetadataReaderFactory(resourcePatternResolver);
            AnnotationTypeFilter annotationTypeFilter = new AnnotationTypeFilter(ShardingTable.class);

            for (Resource resource : resources) {
                if (resource.isReadable()) {
                    MetadataReader metadataReader = metadataReaderFactory.getMetadataReader(resource);
                    if (annotationTypeFilter.match(metadataReader, metadataReaderFactory)) {
                        String className = metadataReader.getClassMetadata().getClassName();
                        try {
                            Class<?> clazz = Class.forName(className);
                            classes.add(clazz);
                            log.debug("扫描到分表实体类: {}", className);
                        } catch (ClassNotFoundException e) {
                            log.warn("无法加载类: {}", className, e);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("扫描包 {} 时发生错误", packageName, e);
        }
        return classes;
    }
    
    /**
     * 基于模板表创建新表（直接使用 JdbcTemplate）
     */
    private boolean createTableLike(String templateTable, String newTable) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法创建表");
            return false;
        }
        try {
            // 检查表是否已存在
            String checkSql = "SELECT COUNT(*) FROM sharding_metadata WHERE physical_table = ?";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, newTable);
            if (count != null && count > 0) {
                log.debug("表已存在: {}", newTable);
                return true;
            }

            // 基于模板表创建新表
            String sql = String.format("CREATE TABLE IF NOT EXISTS %s LIKE %s", newTable, templateTable);
            jdbcTemplate.execute(sql);
            log.info("创建表成功: {} (基于模板表: {})", newTable, templateTable);
            return true;
        } catch (Exception e) {
            log.error("创建表失败: templateTable={}, newTable={}", templateTable, newTable, e);
            return false;
        }
    }

    /**
     * 从 resources 目录读取 SQL 文件并创建模板表
     *
     * @param sqlFileName SQL 文件名（如：user_template.sql）
     * @param logicTable  逻辑表名（用于日志）
     * @return 创建的模板表名，如果失败返回 null
     */
    private String createTemplateTableFromSql(String sqlFileName, String logicTable) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未注入，无法从 SQL 文件创建模板表");
            return null;
        }

        try {
            // 从 resources 目录读取 SQL 文件
            // 支持两种路径：sql/{fileName} 或直接 {fileName}
            Resource resource = null;
            String[] possiblePaths = {
                "sql/" + sqlFileName,
                sqlFileName,
                "db/sql/" + sqlFileName,
                "schema/" + sqlFileName
            };

            for (String path : possiblePaths) {
                try {
                    resource = new ClassPathResource(path);
                    if (resource.exists()) {
                        log.debug("找到 SQL 文件: {}", path);
                        break;
                    }
                } catch (Exception e) {
                    // 继续尝试下一个路径
                }
            }

            if (resource == null || !resource.exists()) {
                log.error("未找到 SQL 文件: {}，尝试的路径: {}", sqlFileName, String.join(", ", possiblePaths));
                return null;
            }

            // 读取 SQL 内容
            String sqlContent;
            try (InputStream inputStream = resource.getInputStream()) {
                sqlContent = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
            }

            if (sqlContent == null || sqlContent.trim().isEmpty()) {
                log.error("SQL 文件内容为空: {}", sqlFileName);
                return null;
            }

            // 从 SQL 中提取表名（支持 CREATE TABLE 和 CREATE TABLE IF NOT EXISTS）
            String tableName = extractTableNameFromSql(sqlContent);
            if (tableName == null) {
                log.error("无法从 SQL 中提取表名: {}", sqlFileName);
                return null;
            }

            // 检查表是否已存在（通过查询 sharding_metadata 表）
            try {
                String checkSql = "SELECT COUNT(*) FROM sharding_metadata WHERE physical_table = ?";
                Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, tableName);
                if (count != null && count > 0) {
                    log.info("模板表 {} 已存在（根据元数据表），跳过创建", tableName);
                    return tableName;
                }
            } catch (Exception e) {
                // 如果元数据表不存在，继续执行创建
                log.debug("检查模板表是否存在时出错，继续创建: {}", e.getMessage());
            }

            // 执行 SQL 创建模板表
            // 处理多语句 SQL（用分号分隔）
            String[] statements = sqlContent.split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--") && !trimmed.startsWith("/*")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                        log.debug("执行 SQL 语句: {}", trimmed.substring(0, Math.min(100, trimmed.length())));
                    } catch (Exception e) {
                        // 忽略已存在的表错误
                        if (!e.getMessage().contains("already exists") && 
                            !e.getMessage().contains("Duplicate table")) {
                            log.warn("执行 SQL 语句失败: {}", e.getMessage());
                        }
                    }
                }
            }

            log.info("从 SQL 文件 {} 成功创建模板表: {}", sqlFileName, tableName);
            return tableName;

        } catch (Exception e) {
            log.error("从 SQL 文件创建模板表失败: {}", sqlFileName, e);
            return null;
        }
    }

    /**
     * 从 SQL 语句中提取表名
     * 支持：CREATE TABLE table_name、CREATE TABLE IF NOT EXISTS table_name
     */
    private String extractTableNameFromSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return null;
        }

        // 移除注释和多余空白
        String cleanedSql = sql.replaceAll("--.*", "")
                .replaceAll("/\\*[\\s\\S]*?\\*/", "")
                .replaceAll("\\s+", " ")
                .trim();

        // 匹配 CREATE TABLE [IF NOT EXISTS] table_name
        Pattern pattern = Pattern.compile(
                "(?i)CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?(?:`)?([a-zA-Z0-9_]+)(?:`)?",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(cleanedSql);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }
}


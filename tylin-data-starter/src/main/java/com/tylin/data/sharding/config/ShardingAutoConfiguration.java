package com.tylin.data.sharding.config;

import com.tylin.data.enums.CreateSQL;
import com.tylin.data.sharding.annotation.Sharding;
import com.tylin.data.sharding.metadata.entity.ShardingMetadata;
import com.tylin.data.sharding.metadata.service.ShardingMetadataService;
import com.tylin.data.sharding.table.TableManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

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
 * 注意：各个组件（DataShardingInterceptor、DataTableRouter、DataQueryService、TableManager）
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
    @Value("${mybatis-plus.configuration.db-type:mysql}")
    private String dbType;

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
            log.info("自动创建分表功能已启用，开始扫描 @Sharding 注解");
            autoCreateShardingTables(context);
        } else {
            log.debug("自动创建分表功能未启用（app.sharding.auto-create-tables=false）");
        }
    }

    
    /**
     * 初始化元数据表
     */
    private void initMetadataTable(JdbcTemplate jdbcTemplate) {
        log.info("检查并创建分表元数据表");
        
        // 先检查表是否存在
        if (tableExists(jdbcTemplate, "sharding_metadata")) {
            log.info("分片元数据表已存在，跳过创建");
            return;
        }
        
        log.info("分片元数据表不存在，开始创建");
        try {
            String createTableSql = CreateSQL.getSqlByDbType(this.dbType);
            if(createTableSql != null) {
                if (createTableSql.indexOf(";") != 0) {
                    String[] sqlStatements = createTableSql.split(";");
                    for (String sql : sqlStatements) {
                        sql = sql.trim();
                        if (!sql.isEmpty() && !sql.equalsIgnoreCase("commit")) {
                            jdbcTemplate.execute(sql);
                        }
                    }
                } else {
                    jdbcTemplate.execute(createTableSql);
                }
            }
            log.info("分片元数据表初始化完成");
        } catch (Exception e) {
            log.warn("初始化分片元数据表失败", e);
        }
    }

    /**
     * 检查表是否存在
     * 根据不同的数据库类型使用不同的查询方式
     *
     * @param jdbcTemplate JdbcTemplate
     * @param tableName 表名
     * @return 表是否存在
     */
    private boolean tableExists(JdbcTemplate jdbcTemplate, String tableName) {
        if (jdbcTemplate == null || tableName == null || tableName.isEmpty()) {
            return false;
        }

        try {
            String checkSql;
            String dbTypeLower = this.dbType != null ? this.dbType.toLowerCase() : "mysql";
            
            switch (dbTypeLower) {
                case "mysql":
                    checkSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
                    break;
                case "postgresql":
                case "pg":
                    checkSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name = ?";
                    break;
                case "dm":
                case "dameng":
                    // 达梦数据库：查询 user_tables（当前用户表）或 dba_tables（所有表）
                    checkSql = "SELECT COUNT(*) FROM user_tables WHERE table_name = UPPER(?)";
                    break;
                case "sqlserver":
                case "sql_server":
                case "mssql":
                    checkSql = "SELECT COUNT(*) FROM sys.tables WHERE name = ?";
                    break;
                case "oracle":
                    checkSql = "SELECT COUNT(*) FROM user_tables WHERE table_name = UPPER(?)";
                    break;
                default:
                    // 默认使用 MySQL 方式
                    checkSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
                    log.debug("未知数据库类型: {}，使用默认 MySQL 方式检查表是否存在", this.dbType);
            }

            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, tableName);
            boolean exists = count != null && count > 0;
            log.debug("检查表是否存在: tableName={}, exists={}", tableName, exists);
            return exists;
        } catch (Exception e) {
            // 如果查询失败，可能是表不存在，也可能是数据库不支持该查询方式
            // 返回 false，让后续的 CREATE TABLE IF NOT EXISTS 来处理
            log.debug("检查表是否存在时出错: tableName={}, error={}", tableName, e.getMessage());
            return false;
        }
    }

    /**
     * 自动创建分表
     * 扫描所有带有 @Sharding 注解的 Mapper 接口，根据配置自动创建分表
     */
    private void autoCreateShardingTables(ApplicationContext context) {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法自动创建分表");
            return;
        }

        if (tableManager == null) {
            log.warn("TableManager 未注入，无法创建分表");
            return;
        }

        try {
            // 收集所有带有 @Sharding 注解的 Mapper 接口
            Set<Class<?>> shardingMapperClasses = new HashSet<>();

            // 1. 扫描 Spring 容器中的 Mapper Bean
            String[] beanNames = context.getBeanNamesForType(Object.class);
            for (String beanName : beanNames) {
                try {
                    Class<?> beanClass = context.getType(beanName);
                    if (beanClass != null && beanClass.isInterface() && beanClass.isAnnotationPresent(Sharding.class)) {
                        shardingMapperClasses.add(beanClass);
                    }
                } catch (Exception e) {
                    // 忽略无法获取类型的 Bean
                }
            }

            // 2. 扫描所有 Mapper 接口（通过 @Mapper 注解）
            String[] mapperBeanNames = context.getBeanNamesForAnnotation(Mapper.class);
            for (String beanName : mapperBeanNames) {
                try {
                    Class<?> mapperClass = context.getType(beanName);
                    if (mapperClass != null && mapperClass.isInterface() && mapperClass.isAnnotationPresent(Sharding.class)) {
                        shardingMapperClasses.add(mapperClass);
                    }
                } catch (Exception e) {
                    log.debug("无法获取 Mapper 类型: {}", beanName);
                }
            }

            // 3. 如果配置了扫描包路径，扫描指定包下的 Mapper 接口
            if (shardingProperties != null && StringUtils.hasText(shardingProperties.getScanPackages())) {
                String[] packages = shardingProperties.getScanPackages().split(",");
                for (String packageName : packages) {
                    packageName = packageName.trim();
                    if (StringUtils.hasText(packageName)) {
                        Set<Class<?>> scannedClasses = scanMapperClassesFromPackage(packageName);
                        shardingMapperClasses.addAll(scannedClasses);
                        log.debug("从包 {} 中扫描到 {} 个带有 @Sharding 注解的 Mapper 接口", packageName, scannedClasses.size());
                    }
                }
            }

            if (shardingMapperClasses.isEmpty()) {
                log.info("未找到带有 @Sharding 注解的 Mapper 接口");
                return;
            }

            log.info("开始自动创建分表，找到 {} 个分表 Mapper 接口", shardingMapperClasses.size());

            for (Class<?> mapperClass : shardingMapperClasses) {
                try {
                    Sharding shardingAnnotation = mapperClass.getAnnotation(Sharding.class);
                    if (shardingAnnotation == null) {
                        continue;
                    }

                    String logicTable = shardingAnnotation.value();
                    String templateTable = shardingAnnotation.templateTable();
                    int tableCount = shardingAnnotation.tableCount();

                    if (logicTable == null || logicTable.isEmpty()) {
                        log.warn("Mapper 接口 {} 的 @Sharding 注解未配置逻辑表名，跳过", mapperClass.getName());
                        continue;
                    }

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

                        // 使用 TableManager 创建分表
                        int successCount = 0;
                        if (tableManager != null) {
                            successCount = tableManager.createTablesLike(actualTemplateTable, physicalTables);
                        } else {
                            log.warn("TableManager 未注入，无法创建分表: logicTable={}", logicTable);
                        }
                        log.info("逻辑表 {} 自动创建分表完成，成功创建 {} 个分表", logicTable, successCount);
                        
                        // 为每个物理表创建基础元数据记录（用于标识物理表存在）
                        if (shardingMetadataService != null && successCount > 0) {
                            log.info("写入元数据库中记录分表情况");
                            int metadataCount = 0;
                            for (int i = 0; i < tableCount; i++) {
                                String physicalTable = logicTable + "_" + i;
                                try {
                                    // 使用特殊标记分片键创建物理表的基础元数据记录
                                    String placeholderShardingKey = "_physical_table_" + i;
                                    
                                    // 检查是否已存在
                                    ShardingMetadata existing = shardingMetadataService.findByLogicTableAndShardingKey(logicTable, placeholderShardingKey);
                                    if (existing == null) {
                                        // 创建元数据记录
                                        String createdTable = shardingMetadataService.getOrCreatePhysicalTableName(
                                                logicTable, placeholderShardingKey, tableCount);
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
                    log.error("自动创建分表失败，Mapper: {}", mapperClass.getName(), e);
                }
            }
        } catch (Exception e) {
            log.error("自动创建分表过程中发生错误", e);
        }
    }

    /**
     * 从指定包路径扫描带有 @Sharding 注解的 Mapper 接口
     *
     * @param packageName 包路径，例如：com.tylin.springai.mapper
     * @return 扫描到的类集合
     */
    private Set<Class<?>> scanMapperClassesFromPackage(String packageName) {
        Set<Class<?>> classes = new HashSet<>();
        try {
            org.springframework.core.io.support.PathMatchingResourcePatternResolver resourcePatternResolver = 
                    new org.springframework.core.io.support.PathMatchingResourcePatternResolver();
            String packageSearchPath = "classpath*:" + packageName.replace('.', '/') + "/**/*.class";
            org.springframework.core.io.Resource[] resources = resourcePatternResolver.getResources(packageSearchPath);

            org.springframework.core.type.classreading.CachingMetadataReaderFactory metadataReaderFactory = 
                    new org.springframework.core.type.classreading.CachingMetadataReaderFactory(resourcePatternResolver);
            org.springframework.core.type.filter.AnnotationTypeFilter annotationTypeFilter = 
                    new org.springframework.core.type.filter.AnnotationTypeFilter(Sharding.class);

            for (org.springframework.core.io.Resource resource : resources) {
                if (resource.isReadable()) {
                    org.springframework.core.type.classreading.MetadataReader metadataReader = 
                            metadataReaderFactory.getMetadataReader(resource);
                    if (annotationTypeFilter.match(metadataReader, metadataReaderFactory)) {
                        String className = metadataReader.getClassMetadata().getClassName();
                        try {
                            Class<?> clazz = Class.forName(className);
                            if (clazz.isInterface()) {
                                classes.add(clazz);
                                log.debug("扫描到分表 Mapper 接口: {}", className);
                            }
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

            // 从 SQL 中提取表名
            String tableName = extractTableNameFromSql(sqlContent);
            if (tableName == null) {
                log.error("无法从 SQL 中提取表名: {}", sqlFileName);
                return null;
            }

            // 检查表是否已存在（使用 TableManager）
            if (tableManager != null && tableManager.tableExists(tableName)) {
                log.info("模板表 {} 已存在，跳过创建", tableName);
                return tableName;
            }

            // 执行 SQL 创建模板表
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


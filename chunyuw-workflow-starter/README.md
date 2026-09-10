# chunyuw Workflow Starter

基于 Flowable 的半集成工作流模块，提供流程部署、启动、任务管理等功能。

## 功能特性

- ✅ **配置与引擎初始化**：从 application.yml 读取配置，手动初始化 ProcessEngine
- ✅ **FlowableService 封装**：提供完整的流程管理 API
- ✅ **流程控制功能**：支持条件判断、多实例审批、角色权限校验
- ✅ **IOC 与使用方式**：支持 Spring IOC 注入，模块化设计

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.chunyuw.workflow</groupId>
    <artifactId>chunyuw-workflow-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 准备 MySQL 数据库

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS flowable DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 可选：创建专用用户
-- CREATE USER 'flowable'@'localhost' IDENTIFIED BY 'flowable123';
-- GRANT ALL PRIVILEGES ON flowable.* TO 'flowable'@'localhost';
-- FLUSH PRIVILEGES;
```

### 3. 配置 application.yml

```yaml
flowable:
  enabled: true
  database:
    url: jdbc:mysql://localhost:3306/flowable?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
    driver-class-name: com.mysql.cj.jdbc.Driver
    database-schema-update: true

# Spring Boot Flowable 自动配置（推荐）
spring:
  flowable:
    enabled: true
    async-executor-enabled: true
    async-executor-activate: true
    async-executor-thread-pool-size: 10
    async-executor-queue-size: 100
    database-schema-update: true
    history-level: full
    job-executor-enabled: true
```

**注意**：由于 Flowable 6.8.1 版本中某些方法可能不存在，建议使用 Spring Boot 的自动配置属性来配置异步执行器，而不是在代码中手动调用这些方法。

**修复说明**：已修复 `setTransactionManager` 方法不存在的问题，现在使用 `SpringProcessEngineConfiguration` 来正确支持事务管理。

### 4. 使用示例

```java
@Service
public class ApprovalService {
    
    @Autowired
    private FlowableService flowableService;
    
    @Autowired
    private WorkflowControlService workflowControlService;
    
    public void startApproval() {
        // 部署流程
        flowableService.deployProcess("processes/approval-process.bpmn20.xml");
        
        // 启动流程
        List<String> approvers = Arrays.asList("manager1", "manager2");
        ProcessInstance processInstance = workflowControlService.startApprovalProcess(
            "approvalProcess", 
            "张三", 
            "李经理", 
            1000.0, 
            "employee", 
            approvers
        );
        
        // 查询任务
        List<Task> tasks = flowableService.getTasksByAssignee("manager1");
        
        // 完成任务
        if (!tasks.isEmpty()) {
            workflowControlService.completeTaskWithRoleCheck(
                tasks.get(0).getId(), 
                "manager1", 
                "manager", 
                true, 
                "同意申请"
            );
        }
    }
}
```

## 核心组件

### FlowableProperties

配置属性类，支持从 application.yml 读取配置：

- `flowable.enabled`: 是否启用模块
- `flowable.database.url`: 数据库连接 URL
- `flowable.database.database-schema-update`: 数据库 schema 更新策略

### FlowableEngineConfig

引擎配置类，手动初始化 ProcessEngine：

- 配置数据源
- 设置数据库 schema 更新策略
- 启用异步执行器
- 注入为 Spring Bean
- 自动扫描组件

### FlowableService

核心服务类，封装流程管理功能：

- `deployProcess()`: 部署流程定义
- `startProcess()`: 启动流程实例
- `getTasksByAssignee()`: 查询用户任务
- `completeTask()`: 完成任务
- `getProcessVariable()`: 获取流程变量
- `setProcessVariable()`: 设置流程变量

### WorkflowControlService

业务控制服务类，处理复杂业务逻辑：

- `startApprovalProcess()`: 启动审批流程（支持条件判断）
- `completeTaskWithRoleCheck()`: 完成任务（支持角色权限校验）
- `handleMultiInstanceApproval()`: 处理多实例审批
- `getUserTasks()`: 获取用户待办任务
- `getProcessStatus()`: 获取流程状态信息

## 流程示例

### 1. 简单流程

```xml
<process id="simpleProcess" name="简单审批流程">
    <startEvent id="startEvent"/>
    <userTask id="managerApproval" flowable:assignee="manager"/>
    <endEvent id="endEvent"/>
</process>
```

### 2. 条件判断流程

```xml
<process id="conditionalProcess" name="条件判断审批流程">
    <startEvent id="startEvent"/>
    <userTask id="managerApproval" flowable:assignee="manager1"/>
    <exclusiveGateway id="amountGateway"/>
    <userTask id="financeApproval" flowable:assignee="finance_manager"/>
    <endEvent id="endEvent"/>
    
    <!-- 金额大于500时流向财务审批 -->
    <sequenceFlow sourceRef="amountGateway" targetRef="financeApproval">
        <conditionExpression>${amount > 500}</conditionExpression>
    </sequenceFlow>
</process>
```

### 3. 多实例审批流程

```xml
<process id="multiInstanceProcess" name="多实例审批流程">
    <startEvent id="startEvent"/>
    <userTask id="multiApproval" flowable:assignee="${approver}">
        <multiInstanceLoopCharacteristics 
            isSequential="false" 
            flowable:collection="${approvers}" 
            flowable:elementVariable="approver">
            <completionCondition>${nrOfCompletedInstances == nrOfInstances}</completionCondition>
        </multiInstanceLoopCharacteristics>
    </userTask>
    <endEvent id="endEvent"/>
</process>
```

## 配置说明

### 数据库配置

支持多种数据库：

- MySQL (默认数据库)
- PostgreSQL
- Oracle
- H2 (内存数据库，用于测试)

### Schema 更新策略

- `true`: 自动创建表
- `false`: 不创建表
- `drop-create`: 删除并重新创建表

### 连接池配置

默认使用 HikariCP 连接池：

- 最大连接数: 20
- 最小空闲连接: 5
- 连接超时: 30秒
- 空闲超时: 10分钟
- 最大生命周期: 30分钟

## 注意事项

1. **不使用 Spring Boot Flowable Starter**：本模块完全手动配置，避免与官方 Starter 冲突
2. **条件判断**：在 BPMN 中使用 `${amount > 500}` 等表达式进行条件判断
3. **多实例审批**：使用 `multiInstanceLoopCharacteristics` 实现并行或顺序审批
4. **角色权限**：在业务代码中进行角色校验，确保只有指定角色能完成任务
5. **流程变量**：支持在流程中传递业务参数，如 employee、amount、role 等

## 扩展功能

可以根据需要扩展以下功能：

- 流程历史查询
- 流程监控和统计
- 流程表单集成
- 流程通知和提醒
- 流程权限管理
